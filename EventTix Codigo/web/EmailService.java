package web;

import jakarta.activation.DataHandler;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import objetos.Ingresso;
import objetos.ItemPedido;
import objetos.PedidoCompra;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Envio real dos QR Codes por e-mail (Seq. 4.6 do diagrama de sequencia), via SMTP.
 *
 * Configuracao: arquivo ".env" na raiz do projeto (veja .env.exemplo) ou variaveis de ambiente
 * do sistema (estas tem prioridade sobre o arquivo):
 *   EVENTTIX_SMTP_USER, EVENTTIX_SMTP_PASSWORD   conta e senha (Gmail: "senha de app")
 *   EVENTTIX_SMTP_HOST (padrao smtp.gmail.com se houver usuario), EVENTTIX_SMTP_PORT (587),
 *   EVENTTIX_SMTP_STARTTLS (true), EVENTTIX_SMTP_FROM (padrao: o proprio usuario)
 *
 * Sem configuracao o envio fica SIMULADO (so uma mensagem no console), e o sistema funciona igual.
 * O envio roda em segundo plano: se falhar, a compra continua aprovada e o pedido mostra o erro
 * com o botao "Reenviar".
 */
public class EmailService {

    private static final String ARQUIVO = ".env";

    /** Uma unica fila: os e-mails saem um por vez, sem travar as paginas. */
    private static final ExecutorService FILA = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "eventtix-email");
        t.setDaemon(true);
        return t;
    });

    /** Resultado do ultimo envio de cada pedido (so em memoria, zera ao reiniciar o servidor). */
    private static final Map<Long, String> STATUS = new ConcurrentHashMap<>();

    static {
        System.setProperty("java.awt.headless", "true"); // geracao do PNG sem tela
    }

    // ================= Configuracao =================

    private static class Config {
        String host, user, senha, from;
        int porta;
        boolean starttls;
    }

    /** Variavel do sistema; se vazia, o valor do .env; se vazio tambem, "". */
    private static String valor(String nome, Map<String, String> arquivo) {
        String v = System.getenv(nome);
        if (v == null || v.isBlank()) {
            v = arquivo.get(nome);
        }
        return v == null ? "" : v.trim();
    }

    /** Le um arquivo .env simples: linhas CHAVE=valor, ignorando vazias e comentarios (#). */
    private static Map<String, String> lerEnv(Path p) {
        Map<String, String> mapa = new HashMap<>();
        if (p == null) {
            return mapa;
        }
        try {
            for (String linha : Files.readAllLines(p, java.nio.charset.StandardCharsets.UTF_8)) {
                String l = linha.trim();
                if (l.isEmpty() || l.startsWith("#") || !l.contains("=")) {
                    continue;
                }
                String chave = l.substring(0, l.indexOf('=')).trim();
                String v = l.substring(l.indexOf('=') + 1).trim();
                if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'")))) {
                    v = v.substring(1, v.length() - 1);
                }
                mapa.put(chave, v);
            }
        } catch (IOException e) {
            System.err.println("[E-mail] Não foi possível ler " + p + ": " + e.getMessage());
        }
        return mapa;
    }

    /** @return a configuracao, ou null se o SMTP nao estiver configurado. */
    private static Config carregarConfig() {
        Map<String, String> arquivo = lerEnv(localizarArquivo());
        Config c = new Config();
        c.user = valor("EVENTTIX_SMTP_USER", arquivo);
        c.senha = valor("EVENTTIX_SMTP_PASSWORD", arquivo).replace(" ", ""); // senha de app vem com espacos
        c.host = valor("EVENTTIX_SMTP_HOST", arquivo);
        if (c.host.isEmpty() && !c.user.isEmpty()) {
            c.host = "smtp.gmail.com";
        }
        if (c.host.isEmpty()) {
            return null;
        }
        String porta = valor("EVENTTIX_SMTP_PORT", arquivo);
        try {
            c.porta = porta.isEmpty() ? 587 : Integer.parseInt(porta);
        } catch (NumberFormatException e) {
            c.porta = 587;
        }
        String starttls = valor("EVENTTIX_SMTP_STARTTLS", arquivo);
        c.starttls = starttls.isEmpty() || Boolean.parseBoolean(starttls);
        String from = valor("EVENTTIX_SMTP_FROM", arquivo);
        c.from = !from.isEmpty() ? from : c.user;
        if (c.from.isEmpty()) {
            c.from = "eventtix@localhost";
        }
        return c;
    }

    /** Procura o .env na pasta atual e nas pastas acima (a raiz do projeto, onde ficam os iniciar.*). */
    private static Path localizarArquivo() {
        Path dir = Paths.get("").toAbsolutePath();
        while (dir != null) {
            Path p = dir.resolve(ARQUIVO);
            if (Files.isRegularFile(p)) {
                return p;
            }
            dir = dir.getParent();
        }
        return null;
    }

    public static boolean configurado() {
        return carregarConfig() != null;
    }

    // ================= Envio =================

    /** Resultado do ultimo envio do pedido ("Enviando...", "Enviado...", "Falhou...") ou null se nunca houve. */
    public static String statusDoPedido(Long pedidoId) {
        return pedidoId == null ? null : STATUS.get(pedidoId);
    }

    /** Enfileira o envio dos QR Codes do pedido ao e-mail do comprador. Nao bloqueia nem lanca erro. */
    public static void enviarQrCodesAsync(PedidoCompra pedido) {
        final Long id = pedido.getId();
        final Config config = carregarConfig();
        if (config == null) {
            STATUS.put(id, "Simulado: SMTP não configurado, nenhum e-mail real foi enviado.");
            System.out.println("[E-mail simulado] SMTP não configurado (veja o README). Pedido #" + id
                    + " → " + pedido.getCliente().getEmail());
            return;
        }
        STATUS.put(id, "Enviando…");
        FILA.submit(() -> {
            try {
                enviar(config, pedido);
                STATUS.put(id, "Enviado para " + pedido.getCliente().getEmail() + " às "
                        + DateTimeFormatter.ofPattern("HH:mm:ss").format(LocalTime.now()) + ".");
                System.out.println("[E-mail] QR Codes do pedido #" + id + " enviados para " + pedido.getCliente().getEmail());
            } catch (Throwable e) {
                String causa = causaRaiz(e);
                STATUS.put(id, "Falhou: " + causa + ". A compra continua aprovada; use \"Reenviar\".");
                System.err.println("[E-mail] Falha ao enviar o pedido #" + id + ": " + causa);
            }
        });
    }

    private static String causaRaiz(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        String m = t.getMessage();
        return t.getClass().getSimpleName() + (m != null ? " — " + m : "");
    }

    private static void enviar(Config c, PedidoCompra pedido) throws MessagingException, IOException {
        Properties props = new Properties();
        props.put("mail.smtp.host", c.host);
        props.put("mail.smtp.port", String.valueOf(c.porta));
        props.put("mail.smtp.starttls.enable", String.valueOf(c.starttls));
        props.put("mail.smtp.connectiontimeout", "10000"); // nao fica preso se nao houver internet
        props.put("mail.smtp.timeout", "15000");
        props.put("mail.smtp.writetimeout", "15000");
        boolean autenticar = !c.user.isEmpty();
        props.put("mail.smtp.auth", String.valueOf(autenticar));

        Session sessao = autenticar
                ? Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(c.user, c.senha);
                    }
                })
                : Session.getInstance(props);

        MimeMessage msg = new MimeMessage(sessao);
        msg.setFrom(new InternetAddress(c.from, "EventTix", "UTF-8"));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(pedido.getCliente().getEmail()));
        msg.setSubject("Seus ingressos — " + pedido.getEvento().getTitulo(), "UTF-8");

        // ---- corpo (texto + HTML) e uma imagem PNG por ingresso ----
        StringBuilder html = new StringBuilder();
        StringBuilder texto = new StringBuilder();
        List<MimeBodyPart> imagens = new ArrayList<>();

        String evento = Util.esc(pedido.getEvento().getTitulo());
        html.append("<div style=\"font-family:Arial,sans-serif;color:#222;max-width:560px\">")
            .append("<h2 style=\"margin-bottom:4px\">Pagamento aprovado! 🎟️</h2>")
            .append("<p>Olá, ").append(Util.esc(pedido.getCliente().getNomeCompleto())).append(". Seguem seus ingressos para <b>")
            .append(evento).append("</b>.</p>")
            .append("<p>📅 ").append(Util.dataHora(pedido.getEvento().getDataHora()))
            .append("<br>📍 ").append(Util.esc(pedido.getEvento().getLocal()))
            .append("<br>Pedido #").append(pedido.getId()).append(" · total ").append(Util.moeda(pedido.getValorTotal())).append("</p>");
        texto.append("Pagamento aprovado!\nEvento: ").append(pedido.getEvento().getTitulo())
             .append("\nData: ").append(Util.dataHora(pedido.getEvento().getDataHora()))
             .append("\nLocal: ").append(pedido.getEvento().getLocal())
             .append("\nPedido #").append(pedido.getId()).append("\n\nIngressos:\n");

        int n = 0;
        for (ItemPedido item : pedido.getItens()) {
            for (Ingresso ing : item.getIngressos()) {
                n++;
                String cid = "qr" + n;
                html.append("<div style=\"border:1px solid #ddd;border-radius:10px;padding:14px;margin:12px 0;text-align:center\">")
                    .append("<div style=\"font-weight:bold\">").append(Util.esc(ing.getNomeParticipante())).append("</div>")
                    .append("<div style=\"color:#666\">").append(Util.esc(item.getLoteIngresso().getNome())).append("</div>")
                    .append("<img src=\"cid:").append(cid).append("\" alt=\"QR Code\" width=\"200\" height=\"200\" style=\"margin:10px 0\"><br>")
                    .append("<code>").append(Util.esc(ing.getQrCode())).append("</code></div>");
                texto.append(n).append(") ").append(ing.getNomeParticipante()).append(" (")
                     .append(item.getLoteIngresso().getNome()).append(") — ").append(ing.getQrCode()).append("\n");

                MimeBodyPart img = new MimeBodyPart();
                img.setDataHandler(new DataHandler(new ByteArrayDataSource(Qr.png(ing.getQrCode(), 300), "image/png")));
                img.setContentID("<" + cid + ">");
                img.setDisposition(MimeBodyPart.INLINE);
                img.setFileName(cid + ".png");
                imagens.add(img);
            }
        }
        html.append("<p style=\"color:#888;font-size:12px\">Apresente o QR Code na entrada do evento. "
                + "Mensagem automática do EventTix.</p></div>");

        MimeBodyPart parteTexto = new MimeBodyPart();
        parteTexto.setText(texto.toString(), "UTF-8");

        MimeBodyPart parteHtml = new MimeBodyPart();
        parteHtml.setContent(html.toString(), "text/html; charset=UTF-8");

        // related = HTML + imagens embutidas; alternative = texto puro OU related
        MimeMultipart related = new MimeMultipart("related");
        related.addBodyPart(parteHtml);
        for (MimeBodyPart img : imagens) {
            related.addBodyPart(img);
        }
        MimeBodyPart parteRelated = new MimeBodyPart();
        parteRelated.setContent(related);

        MimeMultipart alternativa = new MimeMultipart("alternative");
        alternativa.addBodyPart(parteTexto);
        alternativa.addBodyPart(parteRelated);
        msg.setContent(alternativa);

        Transport.send(msg);
    }
}
