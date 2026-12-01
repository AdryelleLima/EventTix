package web;

import daos.AdministradorDao;
import daos.ClienteDao;
import daos.PromotorDao;
import db.ConexaoMySQL;
import objetos.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Caso de uso "Autenticar-se": confere e-mail e senha e devolve o usuario completo. */
public class Autenticacao {

    /** @return o Cliente/Promotor/Administrador logado, ou null se e-mail/senha nao conferem. */
    public static Usuario autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null) {
            return null;
        }
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            try (PreparedStatement stm = conexao.getConnection()
                    .prepareStatement("SELECT id, senha, tipo FROM usuarios WHERE email = ?")) {
                stm.setString(1, email.trim());
                try (ResultSet rs = stm.executeQuery()) {
                    if (!rs.next() || !senha.equals(rs.getString("senha"))) {
                        return null;
                    }
                    Long id = rs.getLong("id");
                    switch (rs.getString("tipo").toLowerCase()) {
                        case "cliente":
                            return new ClienteDao().buscarPorId(id);
                        case "promotor":
                            return new PromotorDao().buscarPorId(id);
                        case "administrador":
                            return new AdministradorDao().buscarPorId(id);
                        default:
                            return null;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao autenticar: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
}
