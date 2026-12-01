package daos;

import db.ConexaoMySQL;
import objetos.Cliente;
import objetos.TipoUsuario;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao{
    
    private final UsuarioDao usuarioDao = new UsuarioDao();

    public void inserir(Cliente cliente){
        if (cliente == null) {
            throw new IllegalArgumentException("O objeto cliente não pode ser nulo.");
        }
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

    public Cliente buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do cliente não pode ser nulo.");
        }

        String sql = "SELECT u.id, u.email, u.senha, c.nome_completo, c.cpf, c.telefone, c.date_nascimento " +
                     "FROM clientes c INNER JOIN usuarios u ON u.id = c.id WHERE c.id = ?";
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            Connection conn = conexao.getConnection();
            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setLong(1, id);
                try (ResultSet rs = stm.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    Date dataSql = rs.getDate("date_nascimento");
                    return new Cliente(
                            rs.getLong("id"), rs.getString("email"), rs.getString("senha"),
                            rs.getString("nome_completo"), rs.getString("cpf"),
                            rs.getString("telefone"),
                            dataSql != null ? dataSql.toLocalDate() : null
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar cliente por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<Cliente> listarTodos() {
        String sql = "SELECT u.id, u.email, u.senha, c.nome_completo, c.cpf, c.telefone, c.date_nascimento " +
                     "FROM clientes c INNER JOIN usuarios u ON u.id = c.id ORDER BY c.id";
        List<Cliente> clientes = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            Connection conn = conexao.getConnection();
            try (PreparedStatement stm = conn.prepareStatement(sql);
                 ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    Date dataSql = rs.getDate("date_nascimento");
                    clientes.add(new Cliente(
                            rs.getLong("id"), rs.getString("email"), rs.getString("senha"),
                            rs.getString("nome_completo"), rs.getString("cpf"),
                            rs.getString("telefone"),
                            dataSql != null ? dataSql.toLocalDate() : null
                    ));
                }
            }
            return clientes;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar clientes: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public void atualizar(Cliente cliente) {
        if (cliente == null || cliente.getId() == null) {
            throw new IllegalArgumentException("Cliente e seu ID são obrigatórios para atualizar.");
        }

        String sqlCliente = "UPDATE clientes SET nome_completo = ?, cpf = ?, telefone = ?, date_nascimento = ? WHERE id = ?";
        String sqlUsuario = "UPDATE usuarios SET email = ?, senha = ? WHERE id = ?";
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmUsuario = conn.prepareStatement(sqlUsuario);
                     PreparedStatement stmCliente = conn.prepareStatement(sqlCliente)) {
                    stmUsuario.setString(1, cliente.getEmail());
                    stmUsuario.setString(2, cliente.getSenha());
                    stmUsuario.setLong(3, cliente.getId());
                    stmUsuario.executeUpdate();

                    stmCliente.setString(1, cliente.getNomeCompleto());
                    stmCliente.setString(2, cliente.getCpf());
                    stmCliente.setString(3, cliente.getTelefone());
                    stmCliente.setDate(4, cliente.getDataNascimento() != null
                            ? Date.valueOf(cliente.getDataNascimento()) : null);
                    stmCliente.setLong(5, cliente.getId());
                    stmCliente.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw new RuntimeException("Erro ao atualizar cliente (transação revertida): " + e.getMessage(), e);
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Erro ao restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro de conexão ao atualizar cliente: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
}
