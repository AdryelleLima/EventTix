package daos;

import db.ConexaoMySQL;
import objetos.Ingresso;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IngressoDao {

    public void inserir(Ingresso ingresso, Long loteIngressoId) {
        if (ingresso == null) {
            throw new IllegalArgumentException("O objeto ingresso não pode ser nulo.");
        }

        String sql = "INSERT INTO ingressos (" +
                     "qr_code, impresso, utilizado, nome_participante, cpf_participante, data_nasc_participante, lote_ingresso_id" +
                     ") VALUES (?, ?, ?, ?, ?, ?, ?)";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stm.setString(1, ingresso.getQrCode());
                stm.setBoolean(2, ingresso.isImpresso());
                stm.setBoolean(3, ingresso.isUtilizado());
                stm.setString(4, ingresso.getNomeParticipante());
                stm.setString(5, ingresso.getCpfParticipante());
                stm.setDate(6, ingresso.getDataNascParticipante() != null
                        ? Date.valueOf(ingresso.getDataNascParticipante())
                        : null);

                if (loteIngressoId != null) {
                    stm.setLong(7, loteIngressoId);
                } else {
                    stm.setNull(7, Types.BIGINT);
                }

                int linhasAfetadas = stm.executeUpdate();
                if (linhasAfetadas == 0) {
                    throw new SQLException("Falha ao inserir ingresso no banco de dados.");
                }

                try (ResultSet generatedKeys = stm.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        ingresso.setId(generatedKeys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir ingresso no banco de dados: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public Ingresso buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do ingresso não pode ser nulo.");
        }

        String sql = "SELECT id, qr_code, impresso, utilizado, nome_participante, cpf_participante, data_nasc_participante " +
                     "FROM ingressos WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, id);

                try (ResultSet rs = stm.executeQuery()) {
                    if (rs.next()) {
                        return mapearIngresso(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar ingresso por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<Ingresso> listarPorLote(Long loteIngressoId) {
        if (loteIngressoId == null) {
            throw new IllegalArgumentException("O ID do lote de ingresso não pode ser nulo.");
        }

        String sql = "SELECT id, qr_code, impresso, utilizado, nome_participante, cpf_participante, data_nasc_participante " +
                     "FROM ingressos WHERE lote_ingresso_id = ? ORDER BY id";

        List<Ingresso> ingressos = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, loteIngressoId);

                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        ingressos.add(mapearIngresso(rs));
                    }
                }
            }
            return ingressos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar ingressos do lote: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<Ingresso> listarPorItemPedido(Long itemPedidoId) {
        if (itemPedidoId == null) {
            throw new IllegalArgumentException("O ID do item do pedido não pode ser nulo.");
        }

        String sql = "SELECT id, qr_code, impresso, utilizado, nome_participante, cpf_participante, data_nasc_participante " +
                     "FROM ingressos WHERE item_pedido_id = ? ORDER BY id";
        List<Ingresso> ingressos = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();
            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, itemPedidoId);
                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        ingressos.add(mapearIngresso(rs));
                    }
                }
            }
            return ingressos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar ingressos do item do pedido: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public void atualizarEstado(Ingresso ingresso) {
        if (ingresso == null || ingresso.getId() == null) {
            throw new IllegalArgumentException("Ingresso e seu ID são obrigatórios para atualizar.");
        }

        String sql = "UPDATE ingressos SET qr_code = ?, impresso = ?, utilizado = ? WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setString(1, ingresso.getQrCode());
                stm.setBoolean(2, ingresso.isImpresso());
                stm.setBoolean(3, ingresso.isUtilizado());
                stm.setLong(4, ingresso.getId());

                stm.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar estado do ingresso: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    private Ingresso mapearIngresso(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String qrCode = rs.getString("qr_code");
        boolean impresso = rs.getBoolean("impresso");
        boolean utilizado = rs.getBoolean("utilizado");
        String nomeParticipante = rs.getString("nome_participante");
        String cpfParticipante = rs.getString("cpf_participante");
        Date dataSql = rs.getDate("data_nasc_participante");
        LocalDate dataNasc = dataSql != null ? dataSql.toLocalDate() : null;

        Ingresso ingresso = new Ingresso(id, nomeParticipante, cpfParticipante, dataNasc);
        ingresso.setQrCode(qrCode);
        ingresso.setImpresso(impresso);
        ingresso.setUtilizado(utilizado);
        return ingresso;
    }
}
