package daos;

import db.ConexaoMySQL;
import objetos.Administrador;
import objetos.TipoUsuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdministradorDao {

    private final UsuarioDao usuarioDao = new UsuarioDao();

    public void inserir(Administrador administrador) {
        if (administrador == null) {
            throw new IllegalArgumentException("O objeto administrador não pode ser nulo.");
        }

        String sqlAdministrador = "INSERT INTO administradores (id, login) VALUES (?, ?)";
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection con = conexao.getConnection();
            con.setAutoCommit(false);

            try {
                // Insere em 'usuarios' e preenche administrador.getId()
                usuarioDao.inserir(administrador, TipoUsuario.ADMINISTRADOR, con);

                // Insere o campo específico em 'administradores' usando o mesmo ID
                try (PreparedStatement stmAdmin = con.prepareStatement(sqlAdministrador)) {
                    stmAdmin.setLong(1, administrador.getId());
                    stmAdmin.setString(2, administrador.getLogin());

                    stmAdmin.executeUpdate();
                }

                con.commit();
            } catch (RuntimeException | SQLException e) {
                try {
                    // Desfaz a inserção em 'usuarios' caso ocorra erro depois (ex.: falha em 'administradores' ou login duplicado), evitando usuário órfão sem registro completo.
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw new RuntimeException("Erro ao inserir administrador (transação revertida): " + e.getMessage(), e);
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Erro ao restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro de conexão ao inserir administrador: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public Administrador buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do administrador não pode ser nulo.");
        }

        String sql = "SELECT u.id, u.email, u.senha, a.login " +
                     "FROM administradores a " +
                     "INNER JOIN usuarios u ON u.id = a.id " +
                     "WHERE a.id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, id);

                try (ResultSet rs = stm.executeQuery()) {
                    if (rs.next()) {
                        return new Administrador(
                                rs.getLong("id"),
                                rs.getString("email"),
                                rs.getString("senha"),
                                rs.getString("login")
                        );
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar administrador por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<Administrador> listarTodos() {
        String sql = "SELECT u.id, u.email, u.senha, a.login " +
                     "FROM administradores a " +
                     "INNER JOIN usuarios u ON u.id = a.id " +
                     "ORDER BY a.id";

        List<Administrador> administradores = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql);
                 ResultSet rs = stm.executeQuery()) {

                while (rs.next()) {
                    administradores.add(new Administrador(
                            rs.getLong("id"),
                            rs.getString("email"),
                            rs.getString("senha"),
                            rs.getString("login")
                    ));
                }
            }
            return administradores;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar administradores: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
}
