package testes;

import objetos.ModalidadePagamento;
import objetos.StatusPedido;
// ============================================================
// EventTix — Bloco 1.1 — Testes dos enums em cinza do Diagrama de Classes
// Autora do teste: Bruna B. Marcelino
// Enums testados: StatusPedido (Req. 8 e 16) e ModalidadePagamento (Req. 14)
//
// Não precisa de biblioteca nenhuma. Para rodar (dentro de "EventTix Codigo"):
//   javac objetos/StatusPedido.java objetos/ModalidadePagamento.java testes/TesteEnums.java -d out
//   java -cp out TesteEnums
// ============================================================
import java.util.Arrays;

public class TesteEnums {

    static int passou = 0;
    static int falhou = 0;

    public static void main(String[] args) {
        // ---- StatusPedido ----
        igual("StatusPedido tem exatamente 3 valores", 3, StatusPedido.values().length);
        igual("StatusPedido na ordem do diagrama",
              "[AGUARDANDO_PAGAMENTO, APROVADO, CANCELADO]",
              Arrays.toString(StatusPedido.values()));
        igual("valueOf(\"APROVADO\") funciona", StatusPedido.APROVADO, StatusPedido.valueOf("APROVADO"));
        lancaErro("StatusPedido rejeita valor inexistente (PENDENTE)", () -> StatusPedido.valueOf("PENDENTE"));
        lancaErro("StatusPedido diferencia maiúsculas (aprovado)", () -> StatusPedido.valueOf("aprovado"));

        // ---- ModalidadePagamento ----
        igual("ModalidadePagamento tem exatamente 2 valores", 2, ModalidadePagamento.values().length);
        igual("ModalidadePagamento na ordem do diagrama",
              "[PIX, CREDITO]",
              Arrays.toString(ModalidadePagamento.values()));
        igual("valueOf(\"PIX\") funciona", ModalidadePagamento.PIX, ModalidadePagamento.valueOf("PIX"));
        lancaErro("ModalidadePagamento rejeita valor inexistente (BOLETO)", () -> ModalidadePagamento.valueOf("BOLETO"));
        lancaErro("ModalidadePagamento diferencia maiúsculas (pix)", () -> ModalidadePagamento.valueOf("pix"));

        System.out.println();
        System.out.println("Resultado: " + passou + " passaram, " + falhou + " falharam.");
        if (falhou > 0) System.exit(1);
    }

    static void igual(String nome, Object esperado, Object obtido) {
        if (esperado.equals(obtido)) { passou++; System.out.println("[OK]    " + nome); }
        else { falhou++; System.out.println("[FALHOU] " + nome + " -> esperado " + esperado + " mas veio " + obtido); }
    }

    static void lancaErro(String nome, Runnable acao) {
        try { acao.run(); falhou++; System.out.println("[FALHOU] " + nome + " -> não lançou erro"); }
        catch (IllegalArgumentException e) { passou++; System.out.println("[OK]    " + nome); }
    }
}
