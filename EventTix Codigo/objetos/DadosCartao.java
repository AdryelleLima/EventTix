package objetos;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Dados de um cartao de credito para a simulacao do gateway (Seq. 4.2 — "valida dados da transacao").
 * Sao usados apenas para validar e NUNCA sao gravados no banco.
 */
public class DadosCartao {

    private final String numero;   // so digitos
    private final String titular;
    private final String validade; // MM/AA
    private final String cvv;

    public DadosCartao(String numero, String titular, String validade, String cvv) {
        this.numero = numero == null ? "" : numero.replaceAll("\\D", "");
        this.titular = titular == null ? "" : titular.trim();
        this.validade = validade == null ? "" : validade.trim();
        this.cvv = cvv == null ? "" : cvv.trim();
    }

    /** @return null se os dados sao validos, ou o motivo da recusa. */
    public String validar() {
        if (titular.isEmpty()) {
            return "nome do titular não informado";
        }
        if (numero.length() != 16 || !passaNoLuhn(numero)) {
            return "número de cartão inválido";
        }
        if (!validade.matches("\\d{2}/\\d{2}")) {
            return "validade inválida (use MM/AA)";
        }
        int mes = Integer.parseInt(validade.substring(0, 2));
        int ano = 2000 + Integer.parseInt(validade.substring(3));
        if (mes < 1 || mes > 12) {
            return "validade inválida (mês de 01 a 12)";
        }
        if (YearMonth.of(ano, mes).isBefore(YearMonth.from(LocalDate.now()))) {
            return "cartão vencido";
        }
        if (!cvv.matches("\\d{3}")) {
            return "CVV inválido (3 dígitos)";
        }
        return null;
    }

    /** Algoritmo de Luhn: o mesmo digito verificador usado pelos cartoes reais. */
    private static boolean passaNoLuhn(String digitos) {
        int soma = 0;
        boolean dobrar = false;
        for (int i = digitos.length() - 1; i >= 0; i--) {
            int d = digitos.charAt(i) - '0';
            if (dobrar) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            soma += d;
            dobrar = !dobrar;
        }
        return soma % 10 == 0;
    }
}
