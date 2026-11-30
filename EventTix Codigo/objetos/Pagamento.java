import java.math.BigDecimal;

// ============================================================
// EventTix — Módulo Verde 2 — Responsável: Rafael Ribeiro
// Classe Pagamento (Req. 14 e 15)
// Agregada por PedidoCompra (0..1). Gateway SIMULADO.
// ============================================================
public class Pagamento {

    // ===== Constantes de status da transação =====
    // (o diagrama pede statusTransacao : String, então usamos constantes
    //  pra não espalhar texto solto pelo código)
    public static final String PENDENTE = "PENDENTE";
    public static final String APROVADO = "APROVADO";
    public static final String RECUSADO = "RECUSADO";

    // ===== Atributos (diagrama de classes) =====
    private Long id;
    private BigDecimal valorTotalCobrado;
    private ModalidadePagamento modalidade;
    private String statusTransacao;

    // ===== Construtor =====
    public Pagamento(BigDecimal valorTotalCobrado, ModalidadePagamento modalidade) {
        this.valorTotalCobrado = valorTotalCobrado;
        this.modalidade = modalidade;
        this.statusTransacao = PENDENTE;
    }

    // ===== Regras de negócio =====

    /**
     * Seq. 3.1: "valida dados da transação" e devolve aprovado | recusado.
     * Simulação: aprova se o valor for positivo e houver modalidade (PIX ou CREDITO).
     */
    public boolean processarPagamento() {
        if (!PENDENTE.equals(statusTransacao)) {
            throw new IllegalStateException("Pagamento já processado: " + statusTransacao);
        }

        boolean valido = valorTotalCobrado != null
                && valorTotalCobrado.compareTo(BigDecimal.ZERO) > 0
                && modalidade != null;

        statusTransacao = valido ? APROVADO : RECUSADO;
        return valido;
    }

    public boolean isAprovado() {
        return APROVADO.equals(statusTransacao);
    }

    // ===== Getters / Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; } // preenchido pelo banco

    public BigDecimal getValorTotalCobrado() { return valorTotalCobrado; }
    public ModalidadePagamento getModalidade() { return modalidade; }
    public String getStatusTransacao() { return statusTransacao; }
    
    public void setStatusTransacao(String statusTransacao) {
        if (statusTransacao == null || statusTransacao.isBlank()) {
            throw new IllegalArgumentException("Status da transação é obrigatório.");
        }
        if (!PENDENTE.equals(statusTransacao)
                && !APROVADO.equals(statusTransacao)
                && !RECUSADO.equals(statusTransacao)) {
            throw new IllegalArgumentException("Status de transação inválido: " + statusTransacao);
        }
        this.statusTransacao = statusTransacao;
    }

    @Override
    public String toString() {
        return "Pagamento{" + modalidade + ", R$ " + valorTotalCobrado + ", " + statusTransacao + "}";
    }

    @Override
    public String toString() {
        return "Pagamento{" + modalidade + ", R$ " + valorTotalCobrado + ", " + statusTransacao + "}";
    }
}
