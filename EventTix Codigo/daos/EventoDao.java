package daos;

import db.ConexaoMySQL;
import objetos.Evento;
import objetos.Promotor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventoDao {

    private final PromotorDao promotorDao = new PromotorDao();

    public void inserir(Evento evento) {
        if (evento == null) {
            throw new IllegalArgumentException("O objeto evento não pode ser nulo.");
        }

        String sql = "INSERT INTO eventos (titulo, data_hora, local, capacidade_maxima, classificacao_etaria, promotor_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stm.setString(1, evento.getTitulo());
                stm.setObject(2, evento.getDataHora()); // LocalDateTime direto: sem conversao de fuso horario
                stm.setString(3, evento.getLocal());
                stm.setInt(4, evento.getCapacidadeMaxima());
                stm.setInt(5, evento.getClassificacaoEtaria());

                if (evento.getPromotor() != null && evento.getPromotor().getId() != null) {
                    stm.setLong(6, evento.getPromotor().getId());
                } else {
                    stm.setNull(6, Types.BIGINT);
                }

                int linhasAfetadas = stm.executeUpdate();
                if (linhasAfetadas == 0) {
                    throw new SQLException("Falha ao inserir evento no banco de dados.");
                }

                try (ResultSet generatedKeys = stm.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        // Requer um setter setId(Long id) na classe Evento
                        evento.setId(generatedKeys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir evento no banco de dados: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
    public Evento buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do evento não pode ser nulo.");
        }

        String sql = "SELECT id, titulo, data_hora, local, capacidade_maxima, classificacao_etaria, promotor_id " +
                     "FROM eventos WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, id);

                try (ResultSet rs = stm.executeQuery()) {
                    if (rs.next()) {
                        return mapearEvento(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar evento por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<Evento> listarTodos() {
        String sql = "SELECT id, titulo, data_hora, local, capacidade_maxima, classificacao_etaria, promotor_id " +
                     "FROM eventos ORDER BY data_hora, id";

        List<Evento> eventos = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql);
                 ResultSet rs = stm.executeQuery()) {

                while (rs.next()) {
                    eventos.add(mapearEvento(rs));
                }
            }
            return eventos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar eventos: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<Evento> listarPorPromotor(Long promotorId) {
        if (promotorId == null) {
            throw new IllegalArgumentException("O ID do promotor não pode ser nulo.");
        }

        String sql = "SELECT id, titulo, data_hora, local, capacidade_maxima, classificacao_etaria, promotor_id " +
                     "FROM eventos WHERE promotor_id = ? ORDER BY data_hora, id";

        List<Evento> eventos = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, promotorId);

                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        eventos.add(mapearEvento(rs));
                    }
                }
            }
            return eventos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar eventos do promotor: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
    private Evento mapearEvento(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String titulo = rs.getString("titulo");
        LocalDateTime dataHora = rs.getObject("data_hora", LocalDateTime.class);
        String local = rs.getString("local");
        int capacidadeMaxima = rs.getInt("capacidade_maxima");
        int classificacaoEtaria = rs.getInt("classificacao_etaria");

        Evento evento = new Evento(id, titulo, dataHora, local, capacidadeMaxima, classificacaoEtaria);

        long promotorId = rs.getLong("promotor_id");
        if (!rs.wasNull()) {
            Promotor promotor = promotorDao.buscarPorId(promotorId);
            evento.setPromotor(promotor);
        }

        return evento;
    }
}
