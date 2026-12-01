package objetos;

// ============================================================
// EventTix — Módulo Verde 2 — Responsável: Rafael Ribeiro
// modificações - responsaveL: Hayanne Adryelle
// Enum ModalidadePagamento (Req. 14)
// ============================================================
public enum ModalidadePagamento {
    PIX("Pix", "pix"),
    CREDITO("Cartão de crédito", "cartao_credito");

    private final String descricao;
    private final String codigoBanco;

    ModalidadePagamento(String descricao, String codigoBanco) {
        this.descricao = descricao;
        this.codigoBanco = codigoBanco;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCodigoBanco() {
        return codigoBanco;
    }

    public static ModalidadePagamento fromCodigoBanco(String codigoBanco) {
        if (codigoBanco == null) {
            throw new IllegalArgumentException("Código da modalidade é obrigatório.");
        }
        for (ModalidadePagamento modalidade : values()) {
            if (modalidade.codigoBanco.equalsIgnoreCase(codigoBanco.trim())) {
                return modalidade;
            }
        }
        throw new IllegalArgumentException("Modalidade inexistente para o código: " + codigoBanco);
    }

    public static ModalidadePagamento fromTexto(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Texto da modalidade é obrigatório.");
        }
        String normalizado = texto.trim();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("Texto da modalidade não pode ser vazio.");
        }
        normalizado = java.text.Normalizer.normalize(normalizado, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace("_", "")
                .replace("-", "")
                .replace(" ", "")
                .toLowerCase();

        for (ModalidadePagamento modalidade : values()) {
            String descricaoNormalizada = java.text.Normalizer.normalize(modalidade.descricao, java.text.Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "")
                    .replace(" ", "")
                    .toLowerCase();
            if (normalizado.equals(modalidade.name().toLowerCase())
                    || normalizado.equals(modalidade.codigoBanco.replace("_", "").toLowerCase())
                    || normalizado.equals(descricaoNormalizada)) {
                return modalidade;
            }
        }
        throw new IllegalArgumentException("Modalidade inexistente: " + texto);
    }
}
