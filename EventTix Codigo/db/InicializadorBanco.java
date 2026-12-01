package db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Aplica o script "DataBase Eventix.sql" no MySQL na primeira conexao de cada
 * execucao (parecido com o Flyway, mas sem framework).
 *
 * O script e idempotente (CREATE ... IF NOT EXISTS): pode rodar quantas vezes
 * quiser sem apagar dados. Para criar tabelas novas, basta adiciona-las ao .sql.
 *
 * O arquivo e procurado em: variavel EVENTTIX_SQL, ou "db/DataBase Eventix.sql"
 * / "EventTix Codigo/db/DataBase Eventix.sql" a partir da pasta atual e das pastas acima.
 */
public class InicializadorBanco {

    private static final String NOME_SCRIPT = "DataBase Eventix.sql";
    private static boolean executado = false;

    /** Executa o script uma unica vez por JVM. */
    public static synchronized void inicializar(String url, String usuario, String senha) throws SQLException {
        if (executado) {
            return;
        }
        Path script = localizarScript();
        if (script == null) {
            throw new SQLException("Script '" + NOME_SCRIPT + "' nao encontrado. "
                    + "Rode a partir da pasta do projeto ou defina EVENTTIX_SQL com o caminho do arquivo.");
        }
        String conteudo;
        try {
            conteudo = new String(Files.readAllBytes(script), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("Nao foi possivel ler o script " + script, e);
        }

        // Conecta sem escolher o banco, pois o script cria o banco (CREATE DATABASE).
        try (Connection c = DriverManager.getConnection(urlSemBanco(url), usuario, senha);
             Statement s = c.createStatement()) {
            for (String comando : dividirComandos(conteudo)) {
                s.execute(comando);
            }
        }
        executado = true;
    }

    /** "jdbc:mysql://host:3306/eventtix?x=y" -> "jdbc:mysql://host:3306/?x=y" */
    static String urlSemBanco(String url) {
        int interrogacao = url.indexOf('?');
        String base = interrogacao >= 0 ? url.substring(0, interrogacao) : url;
        String parametros = interrogacao >= 0 ? url.substring(interrogacao) : "";
        int barra = base.lastIndexOf('/');
        if (barra < "jdbc:mysql://".length()) {
            return url; // url sem nome de banco
        }
        return base.substring(0, barra + 1) + parametros;
    }

    /** Remove comentarios "--" e separa os comandos por ';'. */
    static List<String> dividirComandos(String sql) {
        StringBuilder limpo = new StringBuilder();
        for (String linha : sql.split("\\R")) {
            if (!linha.trim().startsWith("--")) {
                limpo.append(linha).append('\n');
            }
        }
        List<String> comandos = new ArrayList<>();
        for (String parte : limpo.toString().split(";")) {
            if (!parte.trim().isEmpty()) {
                comandos.add(parte.trim());
            }
        }
        return comandos;
    }

    private static Path localizarScript() {
        String env = System.getenv("EVENTTIX_SQL");
        if (env != null && !env.isEmpty() && Files.isRegularFile(Paths.get(env))) {
            return Paths.get(env);
        }
        Path dir = Paths.get("").toAbsolutePath();
        while (dir != null) {
            for (String candidato : new String[] {"db/" + NOME_SCRIPT, "EventTix Codigo/db/" + NOME_SCRIPT}) {
                Path p = dir.resolve(candidato);
                if (Files.isRegularFile(p)) {
                    return p;
                }
            }
            dir = dir.getParent();
        }
        return null;
    }
}
