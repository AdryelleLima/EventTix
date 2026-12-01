package servidor;

import db.ConexaoMySQL;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.jasper.servlet.JasperInitializer;

/**
 * Servidor padrao do EventTix: sobe um Tomcat 10.1 embutido (jars em
 * recursos/tomcat) servindo a pasta "webapp" na raiz do site.
 *
 * Porta padrao 8080; pode ser trocada com a variavel EVENTTIX_PORT.
 * Para parar, use Ctrl+C.
 *
 * Paginas JSP: http://localhost:8080/codigos/jsp/<arquivo>.jsp
 */
public class ServidorEventTix {

    private static final int PORTA_PADRAO = 8080;
    private static final String PASTA_WEBAPP = "webapp";

    public static void main(String[] args) throws LifecycleException, IOException {
        // Garante banco e tabelas antes de atender requisicoes.
        prepararBanco();

        Path webapp = localizarWebapp();
        if (webapp == null) {
            System.err.println("Pasta '" + PASTA_WEBAPP + "' nao encontrada. "
                    + "Execute a partir da pasta do projeto.");
            System.exit(1);
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("eventtix-tomcat").toString());
        tomcat.setPort(porta());
        tomcat.getConnector();

        Context contexto = tomcat.addWebapp("", webapp.toFile().getAbsolutePath());
        contexto.setParentClassLoader(ServidorEventTix.class.getClassLoader());
        // Habilita a compilacao de JSP (equivale ao que o Tomcat instalado faz sozinho).
        contexto.addServletContainerInitializer(new JasperInitializer(), null);

        tomcat.start();
        System.out.println();
        System.out.println("EventTix no ar: http://localhost:" + tomcat.getConnector().getPort() + "/");
        System.out.println("Pasta servida: " + webapp);
        System.out.println("Ctrl+C para parar.");
        tomcat.getServer().await();
    }

    private static void prepararBanco() {
        ConexaoMySQL db = new ConexaoMySQL();
        try {
            db.conectar();
            System.out.println("MySQL conectado e schema aplicado.");
        } catch (Exception e) {
            System.err.println("AVISO: nao foi possivel conectar ao MySQL (" + e.getMessage() + ").");
            System.err.println("O servidor vai subir mesmo assim; paginas que usam o banco vao falhar.");
            System.err.println("Dica: 'docker compose up -d' na raiz do projeto.");
        } finally {
            db.desconectar();
        }
    }

    private static int porta() {
        String v = System.getenv("EVENTTIX_PORT");
        if (v == null || v.isEmpty()) {
            return PORTA_PADRAO;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            System.err.println("EVENTTIX_PORT invalida ('" + v + "'); usando " + PORTA_PADRAO);
            return PORTA_PADRAO;
        }
    }

    /** Procura a pasta do webapp a partir da pasta atual e das pastas acima. */
    private static Path localizarWebapp() {
        Path dir = Paths.get("").toAbsolutePath();
        while (dir != null) {
            for (String candidato : new String[] {PASTA_WEBAPP, "EventTix Codigo" + File.separator + PASTA_WEBAPP}) {
                Path p = dir.resolve(candidato);
                if (Files.isDirectory(p)) {
                    return p;
                }
            }
            dir = dir.getParent();
        }
        return null;
    }
}
