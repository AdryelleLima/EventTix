package web;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Funcoes de apoio usadas pelos JSPs (escape de HTML e formatacao). */
public class Util {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    /** Evita injecao de HTML ao imprimir texto digitado pelo usuario. */
    public static String esc(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString()
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String data(LocalDate d) {
        return d == null ? "" : DATA.format(d);
    }

    /** 20/12/2026 às 21:00 */
    public static String dataHora(LocalDateTime d) {
        return d == null ? "" : DATA.format(d) + " às " + DateTimeFormatter.ofPattern("HH:mm").format(d);
    }

    /** Converte HH:mm (estrito) para LocalTime; null se invalida. */
    public static LocalTime paraHora(String texto) {
        try {
            return LocalTime.parse(texto == null ? "" : texto.trim(), DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return null;
        }
    }

    public static String moeda(BigDecimal v) {
        return v == null ? "" : MOEDA.format(v);
    }

    /** true se o texto tem exatamente 11 digitos (ignorando pontos e tracos). */
    public static boolean cpfTemOnzeDigitos(String cpf) {
        return cpf != null && cpf.replaceAll("\\D", "").length() == 11;
    }

    /** true se o texto tem exatamente 14 digitos (ignorando pontos, barra e traco). */
    public static boolean cnpjTemQuatorzeDigitos(String cnpj) {
        return cnpj != null && cnpj.replaceAll("\\D", "").length() == 14;
    }

    /** "12345678000199" -> "12.345.678/0001-99". */
    public static String formatarCnpj(String cnpj) {
        String d = cnpj == null ? "" : cnpj.replaceAll("\\D", "");
        if (d.length() != 14) {
            return cnpj == null ? "" : cnpj.trim();
        }
        return d.substring(0, 2) + "." + d.substring(2, 5) + "." + d.substring(5, 8)
                + "/" + d.substring(8, 12) + "-" + d.substring(12);
    }

    /** "12345678900" ou "123.456.789-00" -> "123.456.789-00". */
    public static String formatarCpf(String cpf) {
        String d = cpf == null ? "" : cpf.replaceAll("\\D", "");
        if (d.length() != 11) {
            return cpf == null ? "" : cpf.trim();
        }
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    /** Converte dd/mm/aaaa (estrito) para LocalDate; null se invalida. */
    public static LocalDate paraData(String texto) {
        try {
            return LocalDate.parse(texto == null ? "" : texto.trim(),
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
                            .withResolverStyle(java.time.format.ResolverStyle.STRICT));
        } catch (Exception e) {
            return null;
        }
    }

    /** Le um parametro de texto sem nulos e sem espacos nas pontas. */
    public static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    /** Converte para Long ou devolve null se invalido. */
    public static Long paraLong(String valor) {
        try {
            return Long.valueOf(valor.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
