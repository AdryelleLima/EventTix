import java.sql.Connection;
import java.sql.PreparedStatement;

public class ClienteDao{
    
    private final UsuarioDao usuarioDao = new UsuarioDao();

    public void inserir(Cliente cliente){
        String sqlCliente = "INSERT INTO clientes (id, nome_completo, cpf, telefone, date_nascimento) VALUES (?, ?, ?, ?, ?)";
        ConexaoMySQL conexao = new ConexaoMySQL();

        try{
            Connection con = conexao.getConnection();
            con.setAutoCommit(false);
            
            try{ 
                //Reutiliza a logica de inserir em 'usuario' e preenche cliente.getId()
                usuarioDao.inserir(cliente, TipoUsuario.CLIENTE, con);
                try(PreparedStatement stmCliente = con.prepareStatement(sqlCliente)){
                    stmCliente.setLong(1, cliente.getId());
                    stmCliente.setString(2, cliente.getNomeCompleto());
                    stmCliente.setString(3, cliente.getCpf());
                    stmCliente.setString(4, cliente.getTelefone());
                    stmCliente.setDate(5, cliente.getDataNascimento() != null ? Date.valueOf(cliente.getDataNascimento()) : null);
                    stmCliente.executeUpdate();
                }
                con.commit();
            }catch(RuntimeException | SQLException e){
                try{
                    con.rollback();
                }catch(SQLException rollbackEx){
                    e.addSuppressed(rollbackEx);
                }
                throw new RuntimeException("Erro ao inserir cliente (transação revertida): " + e.getMessage(), e);
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Erro ao restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }
        }catch (SQLException e) {
            throw new RuntimeException("Erro de conexão ao inserir cliente: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }

    }
}