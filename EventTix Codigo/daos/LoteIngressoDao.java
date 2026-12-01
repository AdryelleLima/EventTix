package daos;

import db.ConexaoMySQL;
import objetos.LoteIngresso;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LoteIngressoDao {

    public void inserir(LoteIngresso lote, Long eventoId) {
        if (lote == null) {
            throw new IllegalArgumentException("O objeto lote de ingresso não pode ser nulo.");
        }

        String sql = "INSERT INTO lotes_ingresso (nome, preco_base, quantidade_disponivel, evento_id) " +
                     "VALUES (?, ?, ?, ?)";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stm.setString(1, lote.getNome());
                stm.setBigDecimal(2, lote.getPrecoBase());
                stm.setInt(3, lote.getQuantidadeDisponivel());

                if (eventoId != null) {
                    stm.setLong(4, eventoId);
                } else {
                    stm.setNull(4, Types.BIGINT);
                }

                int linhasAfetadas = stm.executeUpdate();
                if (linhasAfetadas == 0) {
                    throw new SQLException("Falha ao inserir lote de ingresso no banco de dados.");
                }

                try (ResultSet generatedKeys = stm.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        // Requer um setter setId(Long id) na classe LoteIngresso
                        lote.setId(generatedKeys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir lote de ingresso: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public LoteIngresso buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do lote de ingresso não pode ser nulo.");
        }

        String sql = "SELECT id, nome, preco_base, quantidade_disponivel " +
                     "FROM lotes_ingresso WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, id);

                try (ResultSet rs = stm.executeQuery()) {
                    if (rs.next()) {
                        return mapearLote(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar lote de ingresso por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<LoteIngresso> listarPorEvento(Long eventoId) {
        if (eventoId == null) {
            throw new IllegalArgumentException("O ID do evento não pode ser nulo.");
        }

        String sql = "SELECT id, nome, preco_base, quantidade_disponivel " +
                     "FROM lotes_ingresso WHERE evento_id = ? ORDER BY id";

        List<LoteIngresso> lotes = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, eventoId);

                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        lotes.add(mapearLote(rs));
                    }
                }
            }
            return lotes;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar lotes do evento: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public void atualizarQuantidadeDisponivel(LoteIngresso lote) {
        if (lote == null || lote.getId() == null) {
            throw new IllegalArgumentException("Lote e seu ID são obrigatórios para atualizar o estoque.");
        }

        String sql = "UPDATE lotes_ingresso SET quantidade_disponivel = ? WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setInt(1, lote.getQuantidadeDisponivel());
                stm.setLong(2, lote.getId());

                stm.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar quantidade disponível do lote: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    /**
     * Baixa o estoque direto no banco, de forma atomica: so desconta se ainda houver
     * quantidade suficiente. Evita overbooking quando duas compras acontecem juntas.
     *
     * @return true se baixou; false se o estoque ja nao era suficiente
     */
    public boolean baixarEstoque(Long loteId, int quantidade) {
        if (loteId == null || quantidade <= 0) {
            throw new IllegalArgumentException("Lote e quantidade maior que zero são obrigatórios.");
        }
        String sql = "UPDATE lotes_ingresso SET quantidade_disponivel = quantidade_disponivel - ? "
                + "WHERE id = ? AND quantidade_disponivel >= ?";
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            try (PreparedStatement stm = conexao.getConnection().prepareStatement(sql)) {
                stm.setInt(1, quantidade);
                stm.setLong(2, loteId);
                stm.setInt(3, quantidade);
                return stm.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao baixar estoque do lote: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    /** Devolve ao lote uma quantidade baixada por engano (usado ao desfazer uma compra que falhou). */
    public void reporEstoque(Long loteId, int quantidade) {
        String sql = "UPDATE lotes_ingresso SET quantidade_disponivel = quantidade_disponivel + ? WHERE id = ?";
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            try (PreparedStatement stm = conexao.getConnection().prepareStatement(sql)) {
                stm.setInt(1, quantidade);
                stm.setLong(2, loteId);
                stm.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao repor estoque do lote: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    private LoteIngresso mapearLote(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nome = rs.getString("nome");
        BigDecimal precoBase = rs.getBigDecimal("preco_base");
        int quantidadeDisponivel = rs.getInt("quantidade_disponivel");

        return new LoteIngresso(id, nome, precoBase, quantidadeDisponivel);
    }
}
