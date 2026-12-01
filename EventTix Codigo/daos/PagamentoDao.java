package daos;

import db.ConexaoMySQL;
import objetos.ModalidadePagamento;
import objetos.Pagamento;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PagamentoDao {

    public void inserir(Pagamento pagamento, Long pedidoCompraId) {
        if (pagamento == null) {
            throw new IllegalArgumentException("O objeto pagamento não pode ser nulo.");
        }

        String sql = "INSERT INTO pagamentos (" +
                     "valor_total_cobrado, modalidade, status_transacao, pedido_compra_id" +
                     ") VALUES (?, ?, ?, ?)";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stm.setBigDecimal(1, pagamento.getValorTotalCobrado());
                stm.setString(2, pagamento.getModalidade() != null ? pagamento.getModalidade().name() : null);
                stm.setString(3, pagamento.getStatusTransacao());

                if (pedidoCompraId != null) {
                    stm.setLong(4, pedidoCompraId);
                } else {
                    stm.setNull(4, Types.BIGINT);
                }

                int linhasAfetadas = stm.executeUpdate();
                if (linhasAfetadas == 0) {
                    throw new SQLException("Falha ao inserir pagamento no banco de dados.");
                }

                try (ResultSet generatedKeys = stm.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pagamento.setId(generatedKeys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir pagamento no banco de dados: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public Pagamento buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do pagamento não pode ser nulo.");
        }

        String sql = "SELECT id, valor_total_cobrado, modalidade, status_transacao " +
                     "FROM pagamentos WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, id);

                try (ResultSet rs = stm.executeQuery()) {
                    if (rs.next()) {
                        return mapearPagamento(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pagamento por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public Pagamento buscarPorPedido(Long pedidoCompraId) {
        if (pedidoCompraId == null) {
            throw new IllegalArgumentException("O ID do pedido de compra não pode ser nulo.");
        }

        String sql = "SELECT id, valor_total_cobrado, modalidade, status_transacao " +
                     "FROM pagamentos WHERE pedido_compra_id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, pedidoCompraId);

                try (ResultSet rs = stm.executeQuery()) {
                    if (rs.next()) {
                        return mapearPagamento(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pagamento do pedido: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<Pagamento> listarTodos() {
        String sql = "SELECT id, valor_total_cobrado, modalidade, status_transacao " +
                     "FROM pagamentos ORDER BY id";

        List<Pagamento> pagamentos = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql);
                 ResultSet rs = stm.executeQuery()) {

                while (rs.next()) {
                    pagamentos.add(mapearPagamento(rs));
                }
            }
            return pagamentos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pagamentos: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public void atualizarStatusTransacao(Pagamento pagamento) {
        if (pagamento == null || pagamento.getId() == null) {
            throw new IllegalArgumentException("Pagamento e seu ID são obrigatórios para atualizar o status.");
        }

        String sql = "UPDATE pagamentos SET status_transacao = ? WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setString(1, pagamento.getStatusTransacao());
                stm.setLong(2, pagamento.getId());

                stm.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status da transação do pagamento: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

   private Pagamento mapearPagamento(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        BigDecimal valorTotalCobrado = rs.getBigDecimal("valor_total_cobrado");

        String modalidadeStr = rs.getString("modalidade");
        ModalidadePagamento modalidade = modalidadeStr != null
                ? ModalidadePagamento.valueOf(modalidadeStr)
                : null;

        String statusTransacao = rs.getString("status_transacao");

        Pagamento pagamento = new Pagamento(valorTotalCobrado, modalidade);
        pagamento.setId(id);
        if (statusTransacao != null) {
            pagamento.setStatusTransacao(statusTransacao);
        }
        return pagamento;
    }
}
