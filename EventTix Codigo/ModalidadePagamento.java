// ============================================================
// EventTix — Módulo Verde 2 — Responsável: Rafael Ribeiro
// Enum ModalidadePagamento (Req. 14)
// ============================================================
public enum ModalidadePagamento {

    // ===== Valores =====
    // (descrição para a tela, código usado no banco de dados)
    PIX("Pix", "pix"),
    CREDITO("Cartão de crédito", "cartao_credito");

    // ===== Atributos =====
    private final String descricao;    // texto amigável para a tela HTML / e-mail
    private final String codigoBanco;  // valor gravado na coluna "modalidade" do banco

    // ===== Construtor =====
    // Construtor de enum é sempre privado: só os valores acima podem existir.
    ModalidadePagamento(String descricao, String codigoBanco) {
        this.descricao = descricao;
        this.codigoBanco = codigoBanco;
    }

    // ===== Getters =====
    public String getDescricao() { return descricao; }
    public String getCodigoBanco() { return codigoBanco; }

    // ===== Conversões =====

    /**
     * Converte o valor que vem do banco ("pix", "cartao_credito") de volta para o enum.
     * Resolve a diferença entre o nome no Java (CREDITO) e no banco (cartao_credito).
     */
    public static ModalidadePagamento fromCodigoBanco(String codigo) {
        for (ModalidadePagamento m : values()) {
            if (m.codigoBanco.equalsIgnoreCase(codigo)) return m;
        }
        throw new IllegalArgumentException("Modalidade desconhecida no banco: " + codigo);
    }

    /**
     * Converte o texto escolhido na tela/formulário ("PIX", "credito", "Cartão de crédito")
     * para o enum. Aceita o nome do enum, o código do banco ou a descrição, sem diferenciar
     * maiúsculas de minúsculas.
     */
    public static ModalidadePagamento fromTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Modalidade de pagamento não informada.");
        }
        String t = texto.trim();
        for (ModalidadePagamento m : values()) {
            if (m.name().equalsIgnoreCase(t)
                    || m.codigoBanco.equalsIgnoreCase(t)
                    || m.descricao.equalsIgnoreCase(t)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Modalidade de pagamento inválida: " + texto);
    }
}
