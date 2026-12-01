package objetos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Evento {
    private Long id;
    private String titulo;
    private LocalDateTime dataHora;
    private String local;
    private int capacidadeMaxima;
    private int classificacaoEtaria;
    private boolean autorizado = true;

    // Associação "possui" do diagrama: um Evento possui vários lotes de ingresso.
    private List<LoteIngresso> lotes = new ArrayList<>();

    // Associação "cadastra" do diagrama: quem cadastrou o evento.
    // Não entra no construtor para não quebrar o código dos outros módulos;
    // é preenchido depois com setPromotor().
    private Promotor promotor;

    // Construtor feito para receber os dados do evento.
    public Evento(Long id, String titulo, LocalDateTime dataHora, String local, int capacidadeMaxima, int classificacaoEtaria) {
        this.id = id;
        this.titulo = titulo;
        this.dataHora = dataHora;
        this.local = local;
        this.capacidadeMaxima = capacidadeMaxima;
        this.classificacaoEtaria = classificacaoEtaria;
    }

    // Compatibilidade: quem só tem a data (sem horário) cria o evento às 00:00.
    public Evento(Long id, String titulo, LocalDate data, String local, int capacidadeMaxima, int classificacaoEtaria) {
        this(id, titulo, data != null ? data.atStartOfDay() : null, local, capacidadeMaxima, classificacaoEtaria);
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(int capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public int getClassificacaoEtaria() {
        return classificacaoEtaria;
    }

    public void setClassificacaoEtaria(int classificacaoEtaria) {
        this.classificacaoEtaria = classificacaoEtaria;
    }

    public Promotor getPromotor() {
        return promotor;
    }

    public void setPromotor(Promotor promotor) {
        this.promotor = promotor;
    }

    // Lotes do evento

    public List<LoteIngresso> getLotes() {
        return lotes;
    }

    // Adiciona um lote de ingressos a este evento.
    public void adicionarLote(LoteIngresso lote) {
        lotes.add(lote);
    }

    // Método comportamental exigido pelo diagrama

    // Verifica se uma pessoa com a idade informada pode entrar no evento.
    // Ex.: classificação 18 -> só entra quem tem 18 anos ou mais.
    public boolean permitidaIdade(int idade) {
        return idade >= classificacaoEtaria;
    }
    // validação dupla para checagem de idade
    public boolean autorizado(boolean ehAdulto) {
        autorizado = ehAdulto || classificacaoEtaria < 18;
        return autorizado;
    }
}
