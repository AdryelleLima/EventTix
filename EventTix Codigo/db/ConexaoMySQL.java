package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Responsavel por abrir e fechar a conexao com o banco MySQL via JDBC.
 *
 * Requer o driver MySQL Connector/J (mysql-connector-j) no classpath.
 *
 * As credenciais podem ser definidas por variaveis de ambiente
 * (EVENTTIX_DB_URL, EVENTTIX_DB_USER, EVENTTIX_DB_PASSWORD); caso nao existam,
 * sao usados os valores padrao abaixo. Nao commite senhas reais no repositorio.
 */
public class ConexaoMySQL {

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/eventtix?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "root";

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private Connection conn;
    private Statement stm;

    /** Abre a conexao e cria o Statement. */
    public Connection conectar() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            return conn;
        }
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC do MySQL nao encontrado no classpath: " + DRIVER, e);
        }
        String url = valor("EVENTTIX_DB_URL", URL_PADRAO);
        String usuario = valor("EVENTTIX_DB_USER", USUARIO_PADRAO);
        String senha = valor("EVENTTIX_DB_PASSWORD", SENHA_PADRAO);
        // Cria banco e tabelas se ainda nao existirem (uma vez por execucao).
        InicializadorBanco.inicializar(url, usuario, senha);
        conn = DriverManager.getConnection(url, usuario, senha);
        stm = conn.createStatement();
        return conn;
    }

    /** Retorna o Statement da conexao atual (conecta se necessario). */
    public Statement getStatement() throws SQLException {
        conectar();
        return stm;
    }

    public Connection getConnection() throws SQLException {
        return conectar();
    }

    /** Fecha Statement e Connection. */
    public void desconectar() {
        try {
            if (stm != null) {
                stm.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar Statement: " + e.getMessage());
        } finally {
            stm = null;
        }
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar Connection: " + e.getMessage());
        } finally {
            conn = null;
        }
    }

    private static String valor(String variavel, String padrao) {
        String v = System.getenv(variavel);
        return (v == null || v.isEmpty()) ? padrao : v;
    }

    /** Teste rapido: java -cp .;mysql-connector-j.jar ConexaoMySQL */
    public static void main(String[] args) {
        ConexaoMySQL db = new ConexaoMySQL();
        try {
            db.conectar();
            System.out.println("Conexao com o MySQL estabelecida com sucesso!");
        } catch (SQLException e) {
            System.err.println("Falha na conexao: " + e.getMessage());
        } finally {
            db.desconectar();
        }
    }
}
