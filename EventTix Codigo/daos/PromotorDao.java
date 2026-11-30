import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PromotorDao {

    private final UsuarioDao usuarioDao = new UsuarioDao();

    public void inserir(Promotor promotor) {
        if (promotor == null) {
            throw new IllegalArgumentException("O objeto promotor não pode ser nulo.");
        }

        String sqlPromotor = "INSERT INTO promotores (id, razao_social, cnpj) VALUES (?, ?, ?)";
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection con = conexao.getConnection();
            con.setAutoCommit(false);

            try {
                // 1. Insere em 'usuarios' e preenche promotor.getId()
                usuarioDao.inserir(promotor, TipoUsuario.PROMOTOR, con);

                // 2. Insere os dados específicos em 'promotores' com o mesmo ID
                try (PreparedStatement stmPromotor = con.prepareStatement(sqlPromotor)) {
                    stmPromotor.setLong(1, promotor.getId());
                    stmPromotor.setString(2, promotor.getRazaoSocial());
                    stmPromotor.setString(3, promotor.getCnpj());

                    stmPromotor.executeUpdate();
                }

                con.commit();
            } catch (RuntimeException | SQLException e) {
                try {
                    // Desfaz a inserção em 'usuarios' caso ocorra erro depois (ex.: falha em 'promotores' ou CNPJ duplicado), evitando usuário órfão sem registro completo.
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw new RuntimeException("Erro ao inserir promotor (transação revertida): " + e.getMessage(), e);
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Erro ao restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro de conexão ao inserir promotor: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
    public Promotor buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do promotor não pode ser nulo.");
        }

        String sql = "SELECT u.id, u.email, u.senha, p.razao_social, p.cnpj " +
                     "FROM promotores p " +
                     "INNER JOIN usuarios u ON u.id = p.id " +
                     "WHERE p.id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, id);

                try (ResultSet rs = stm.executeQuery()) {
                    if (rs.next()) {
                        return new Promotor(
                                rs.getLong("id"),
                                rs.getString("email"),
                                rs.getString("senha"),
                                rs.getString("razao_social"),
                                rs.getString("cnpj")
                        );
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar promotor por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
}
