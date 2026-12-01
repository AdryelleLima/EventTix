package objetos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ItemPedido {
    private Long id;
    private int quantidade;
    private BigDecimal subtotal;
    private LoteIngresso loteIngresso;
    private List<Ingresso> ingressos;

    // Construtor recebendo o lote referenciado e a quantidade comprada
    public ItemPedido(LoteIngresso loteIngresso, int quantidade) {
        this.loteIngresso = loteIngresso;
        this.quantidade = quantidade;
        this.ingressos = new ArrayList<>();
        this.subtotal = calcularSubtotal();
    }

    // Getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public LoteIngresso getLoteIngresso() {
        return loteIngresso;
    }

    public List<Ingresso> getIngressos() {
        return ingressos;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
        this.subtotal = calcularSubtotal();
    }

    // Métodos comportamentais exigidos pelo diagrama
    public final BigDecimal calcularSubtotal() {
        // Subtotal = preço base do lote x quantidade de ingressos do item
        this.subtotal = loteIngresso.getPrecoBase().multiply(BigDecimal.valueOf(quantidade));
        return this.subtotal;
    }

    public void adicionarIngresso(Ingresso ingresso) {
        // Vincula cada ingresso gerado (1..*) a este item de pedido
        this.ingressos.add(ingresso);
    }
}
