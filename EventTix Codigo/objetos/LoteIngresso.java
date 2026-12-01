package objetos;

import java.math.BigDecimal;

public class LoteIngresso {
    private Long id;
    private String nome;
    private BigDecimal precoBase;
    private int quantidadeDisponivel;

    // Construtor feito para guardar os dados do lote (ex.: "1º Lote", "VIP").
    public LoteIngresso(Long id, String nome, BigDecimal precoBase, int quantidadeDisponivel) {
        this.id = id;
        this.nome = nome;
        this.precoBase = precoBase;
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

   
    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(BigDecimal precoBase) {
        this.precoBase = precoBase;
    }

    
    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    // Métodos comportamentais exigidos pelo diagrama

    // Informa se o lote ainda tem a quantidade de ingressos pedida.
    public boolean temDisponibilidade(int qtd) {
        return qtd > 0 && quantidadeDisponivel >= qtd;
    }

    // Diminui o estoque quando ingressos são vendidos.
    // Se não houver estoque suficiente, avisa com um erro em vez de deixar o valor negativo.
    public void baixarEstoque(int qtd) {
        if (!temDisponibilidade(qtd)) {
            throw new IllegalArgumentException("Estoque insuficiente no lote: " + nome);
        }
        quantidadeDisponivel -= qtd;
    }
}

