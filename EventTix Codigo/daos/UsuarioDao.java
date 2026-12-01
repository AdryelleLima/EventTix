package daos;

import db.ConexaoMySQL;
import objetos.TipoUsuario;
import objetos.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UsuarioDao{

    public <T extends Usuario> void inserir(T usuario, TipoUsuario tipo) {
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            inserir(usuario, tipo, conexao.getConnection());
        } catch (SQLException e) {
            throw new RuntimeException("Erro de conexão ao inserir usuário: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
   
    public <T extends Usuario> void inserir(T usuario, TipoUsuario tipo, Connection conn) {
        String sql = "INSERT INTO usuarios (email, senha, tipo) VALUES (?, ?, ?)";

        try (PreparedStatement stm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            String tipoUsuario = tipo.name().toLowerCase();

            stm.setString(1, usuario.getEmail());
            stm.setString(2, usuario.getSenha());
            stm.setString(3, tipoUsuario);

            int linhasAfetadas = stm.executeUpdate();
            if (linhasAfetadas == 0) {
                throw new SQLException("Falha ao inserir usuário no banco de dados.");
            }

            try (ResultSet generatedKeys = stm.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    usuario.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Não foi possível obter o ID gerado para o usuário.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir usuário no banco de dados: " + e.getMessage(), e);
        }
    }
}
