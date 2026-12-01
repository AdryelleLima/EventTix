package testes;

import objetos.ModalidadePagamento;
// ============================================================
// EventTix — Bloco 1.1 — Testes do ModalidadePagamento COM atributos
// Autora do teste: Bruna B. Marcelino
// ATENCAO: depende do PR #13 do Rafael (atributos descricao/codigoBanco,
// fromCodigoBanco e fromTexto). Sem ele mesclado, este arquivo NAO compila.
// Para o teste dos valores basicos, use TesteEnums.java.
//
// Para rodar (dentro de "EventTix Codigo"):
//   javac objetos/ModalidadePagamento.java testes/TesteModalidadePagamentoDetalhado.java -d out
//   java -cp out TesteModalidadePagamentoDetalhado
// ============================================================
public class TesteModalidadePagamentoDetalhado {

    static int passou = 0;
    static int falhou = 0;

    public static void main(String[] args) {
        // Atributos
        igual("PIX descricao", "Pix", ModalidadePagamento.PIX.getDescricao());
        igual("PIX codigoBanco", "pix", ModalidadePagamento.PIX.getCodigoBanco());
        igual("CREDITO descricao", "Cartão de crédito", ModalidadePagamento.CREDITO.getDescricao());
        igual("CREDITO codigoBanco", "cartao_credito", ModalidadePagamento.CREDITO.getCodigoBanco());

        // fromCodigoBanco
        igual("fromCodigoBanco(\"pix\")", ModalidadePagamento.PIX, ModalidadePagamento.fromCodigoBanco("pix"));
        igual("fromCodigoBanco(\"cartao_credito\")", ModalidadePagamento.CREDITO, ModalidadePagamento.fromCodigoBanco("cartao_credito"));
        igual("fromCodigoBanco ignora maiúsculas", ModalidadePagamento.CREDITO, ModalidadePagamento.fromCodigoBanco("CARTAO_CREDITO"));
        lancaErro("fromCodigoBanco rejeita \"boleto\"", () -> ModalidadePagamento.fromCodigoBanco("boleto"));
        lancaErro("fromCodigoBanco rejeita null", () -> ModalidadePagamento.fromCodigoBanco(null));

        // fromTexto
        for (String t : new String[] {"PIX", "pix", "Pix", "  pix  "})
            igual("fromTexto(\"" + t + "\") -> PIX", ModalidadePagamento.PIX, ModalidadePagamento.fromTexto(t));
        for (String t : new String[] {"CREDITO", "credito", "cartao_credito", "Cartão de crédito", "cartão de crédito"})
            igual("fromTexto(\"" + t + "\") -> CREDITO", ModalidadePagamento.CREDITO, ModalidadePagamento.fromTexto(t));
        lancaErro("fromTexto rejeita vazio", () -> ModalidadePagamento.fromTexto(""));
        lancaErro("fromTexto rejeita só espaços", () -> ModalidadePagamento.fromTexto("   "));
        lancaErro("fromTexto rejeita null", () -> ModalidadePagamento.fromTexto(null));
        lancaErro("fromTexto rejeita \"boleto\"", () -> ModalidadePagamento.fromTexto("boleto"));

        // Ida e volta
        for (ModalidadePagamento m : ModalidadePagamento.values())
            igual("ida e volta " + m, m, ModalidadePagamento.fromCodigoBanco(m.getCodigoBanco()));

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
