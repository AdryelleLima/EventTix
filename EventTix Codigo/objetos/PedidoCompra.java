package objetos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ============================================================
// EventTix — Módulo Verde 2 — Responsável: Rafael Ribeiro
// Classe PedidoCompra (Req. 7, 8, 9, 10, 11, 12, 13, 14, 16, 17)
// ============================================================
public class PedidoCompra {

    // ===== Constantes =====
    private static final BigDecimal TAXA_CONVENIENCIA = new BigDecimal("0.10"); // Req. 13 (+10%)

    // ===== Atributos (diagrama de classes) =====
    private Long id;
    private LocalDate dataCriacao;
    private StatusPedido status;
    private BigDecimal subtotalItens;     // Σ subtotais (sem taxa)
    private BigDecimal taxaConveniencia;  // 10% destacado (exigência do STJ)
    private BigDecimal valorTotal;        // subtotalItens + taxaConveniencia

    // ===== Associações =====
    private final Cliente cliente;                          // Cliente 1 --realiza--> 0..* PedidoCompra
    private final Evento evento;                            // vem de criarPedido(evento) no diag. de sequência
    private final List<ItemPedido> itens = new ArrayList<>(); // composição 1 ◆-- 1..* ItemPedido
    private Pagamento pagamento;                            // agregação 1 ◇-- 0..1 Pagamento

    // ===== Construtor — Seq. 1: criarPedido(evento) =====
    public PedidoCompra(Cliente cliente, Evento evento) {
        if (cliente == null || evento == null) {
            throw new IllegalArgumentException("Cliente e evento são obrigatórios.");
        }
        this.cliente = cliente;
        this.evento = evento;
        this.status = StatusPedido.AGUARDANDO_PAGAMENTO; // Req. 8
        this.dataCriacao = LocalDate.now();              // Req. 8
        this.subtotalItens = BigDecimal.ZERO;
        this.taxaConveniencia = BigDecimal.ZERO;
        this.valorTotal = BigDecimal.ZERO;

        // Seq. 1.1 e 1.2 — «break» [idade < censura]
        if (!validarIdades()) {
            throw new IllegalStateException(
                "Compra bloqueada: idade " + cliente.calcularIdade() + " abaixo da classificação do evento.");
        }
    }

    /**
     * Construtor interno para reidratar pedidos vindos do banco sem executar
     * novamente regras de criação (idade, status inicial e data atual).
     */
    public PedidoCompra(Cliente cliente, Evento evento, boolean restaurar) {
        if (cliente == null || evento == null) {
            throw new IllegalArgumentException("Cliente e evento são obrigatórios.");
        }
        this.cliente = cliente;
        this.evento = evento;
        this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
        this.dataCriacao = LocalDate.now();
        this.subtotalItens = BigDecimal.ZERO;
        this.taxaConveniencia = BigDecimal.ZERO;
        this.valorTotal = BigDecimal.ZERO;
    }

    // ===== Regras de negócio =====

    /** Seq. 1.1 + 1.2 — Req. 3 e 10: bloqueia a compra se o cliente não tem idade. */
    public final boolean validarIdades() {
        return evento.permitidaIdade(cliente.calcularIdade());
    }

    /** Seq. 2 — Req. 9 e 11: adiciona um item verificando o estoque do lote. */
    public void adicionarItem(LoteIngresso lote, int qtd) {
        garantirStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        if (lote == null || qtd <= 0) {
            throw new IllegalArgumentException("Lote obrigatório e quantidade maior que zero.");
        }

        // CORREÇÃO: o lote precisa ser do MESMO evento do pedido. Sem isso, dava pra
        // validar a idade num evento livre e adicionar o lote de um evento 18+.
        if (!evento.getLotes().contains(lote)) {
            throw new IllegalArgumentException("O lote " + lote.getNome() + " não pertence ao evento do pedido.");
        }

        // Soma o que já está no pedido desse mesmo lote, pra não furar o estoque
        // adicionando o mesmo lote duas vezes.
        int qtdJaNoPedido = 0;
        for (ItemPedido i : itens) {
            if (i.getLoteIngresso() == lote) qtdJaNoPedido += i.getQuantidade();
        }

        // Seq. 2.1 — «break» [qtd > disponível]
        if (!lote.temDisponibilidade(qtdJaNoPedido + qtd)) {
            throw new IllegalStateException("Estoque insuficiente no lote " + lote.getNome() + ".");
        }

        // Mudou a quantidade de ingressos: os participantes informados antes deixam de valer.
        limparParticipantes();
        // Seq. 2.2 — «create» ItemPedido (subtotal = qtd × precoBase é calculado lá)
        itens.add(new ItemPedido(lote, qtd));
        calcularTotal();
    }

    /** Req. 13: taxa de 10% sobre a soma dos subtotais (atualiza subtotalItens e taxaConveniencia). */
    public BigDecimal calcularTaxaConveniencia() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemPedido i : itens) {
            soma = soma.add(i.calcularSubtotal());
        }
        subtotalItens = soma.setScale(2, RoundingMode.HALF_UP);
        taxaConveniencia = soma.multiply(TAXA_CONVENIENCIA).setScale(2, RoundingMode.HALF_UP);
        return taxaConveniencia;
    }

    /** Req. 12 e 13: valorTotal = subtotalItens + taxaConveniencia */
    public BigDecimal calcularTotal() {
        calcularTaxaConveniencia();
        valorTotal = subtotalItens.add(taxaConveniencia);
        return valorTotal;
    }

    /**
     * Seq. 3 — caso de uso "Informar dados dos participantes" (Req. 3 e 10).
     * «loop» [para cada participante] cria o Ingresso e «loop» [para cada ingresso]
     * valida a idade; «break» [permitidaIdade = false] → "participante não permitido".
     *
     * Precisa de exatamente um participante por ingresso comprado, na ordem dos itens
     * do pedido. O QR Code só é gerado na aprovação do pagamento (Seq. 4.5).
     */
    public void informarParticipantes(List<Ingresso> participantes) {
        garantirStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        if (itens.isEmpty()) {
            throw new IllegalStateException("Adicione itens ao pedido antes de informar os participantes.");
        }
        int totalIngressos = 0;
        for (ItemPedido i : itens) totalIngressos += i.getQuantidade();
        if (participantes == null || participantes.size() != totalIngressos) {
            throw new IllegalArgumentException("Informe os dados de " + totalIngressos
                + " participante(s), um para cada ingresso.");
        }
        // Valida TUDO antes de mexer no pedido (se um falhar, nada fica pela metade).
        for (Ingresso p : participantes) {
            if (p == null || p.getNomeParticipante() == null || p.getNomeParticipante().isBlank()) {
                throw new IllegalArgumentException("Nome do participante é obrigatório.");
            }
            String cpf = p.getCpfParticipante() == null ? "" : p.getCpfParticipante().replaceAll("\\D", "");
            if (cpf.length() != 11) {
                throw new IllegalArgumentException("CPF de " + p.getNomeParticipante() + " inválido: precisa ter 11 dígitos.");
            }
            if (p.getDataNascParticipante() == null || p.getDataNascParticipante().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Data de nascimento de " + p.getNomeParticipante() + " inválida.");
            }
            // Seq. 3.2.1 e 3.2.2 — «break» [permitidaIdade = false]
            if (!evento.permitidaIdade(p.calcularIdadeParticipante())) {
                throw new IllegalStateException("Participante não permitido: " + p.getNomeParticipante()
                    + " tem " + p.calcularIdadeParticipante() + " anos e o evento exige "
                    + evento.getClassificacaoEtaria() + ".");
            }
        }
        limparParticipantes();
        int posicao = 0;
        for (ItemPedido i : itens) {
            for (int k = 0; k < i.getQuantidade(); k++) {
                i.adicionarIngresso(participantes.get(posicao++));
            }
        }
    }

    /** true se todos os ingressos do pedido ja tem participante informado. */
    public boolean participantesInformados() {
        if (itens.isEmpty()) return false;
        for (ItemPedido i : itens) {
            if (i.getIngressos().size() != i.getQuantidade()) return false;
        }
        return true;
    }

    private void limparParticipantes() {
        for (ItemPedido i : itens) {
            i.getIngressos().clear();
        }
    }

    /** Seq. 3 — Req. 14 e 15: paga o pedido e decide o «alt». */
    public boolean pagar(ModalidadePagamento modalidade) {
        return pagar(modalidade, null);
    }

    /**
     * Seq. 4 com dados do cartao. Se vier um cartao, o gateway simulado o valida (Seq. 4.2);
     * sem cartao vale a simulacao antiga (aprova se valor e modalidade forem validos).
     * Recusado: o pedido fica CANCELADO e nenhum ingresso e emitido; nada e cobrado e o estoque
     * nao e mexido, entao nao ha o que estornar.
     */
    public boolean pagar(ModalidadePagamento modalidade, DadosCartao cartao) {
        garantirStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        if (itens.isEmpty()) {
            throw new IllegalStateException("Pedido sem itens não pode ser pago.");
        }

        // CORREÇÃO: confere o estoque ANTES de cobrar. Se outro cliente comprou
        // o último ingresso enquanto este estava no carrinho, cancela sem cobrar.
        if (!estoqueSuficienteParaTodos()) {
            status = StatusPedido.CANCELADO;
            throw new IllegalStateException("Estoque esgotou antes do pagamento. Pedido cancelado, nada foi cobrado.");
        }

        pagamento = new Pagamento(calcularTotal(), modalidade);

        // Seq. 3.1 — processarPagamento()
        boolean aprovado = cartao != null ? pagamento.processarPagamento(cartao) : pagamento.processarPagamento();
        if (aprovado) {
            aprovar();                         // «alt» [pagamento aprovado]
            return true;
        } else {
            limparParticipantes();             // recusado: nenhum ingresso e emitido
            status = StatusPedido.CANCELADO;   // «alt» [pagamento recusado] → informa recusa
            return false;
        }
    }

    /** Seq. 3.2 a 3.4 — Req. 16 e 17: baixa estoque, aprova e emite ingressos. */
    public void aprovar() {
        garantirStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        if (pagamento == null || !pagamento.isAprovado()) {
            throw new IllegalStateException("Só é possível aprovar com pagamento aprovado.");
        }

        // 1ª passada: confere TUDO antes de mexer no estoque
        // (evita baixar metade dos lotes e falhar no meio → overbooking)
        if (!estoqueSuficienteParaTodos()) {
            throw new IllegalStateException("Um dos lotes esgotou antes da aprovação.");
        }

        // 2ª passada: Seq. 3.2 — baixarEstoque(qtd)
        for (ItemPedido i : itens) {
            i.getLoteIngresso().baixarEstoque(i.getQuantidade());
        }

        status = StatusPedido.APROVADO; // Req. 16

        // Seq. 3.3 — gera o qrCode de cada Ingresso (ItemPedido ◆ gera 1..* Ingresso).
        // Se os participantes foram informados (Seq. 3), os ingressos já existem e só
        // recebem o QR. Se não foram, o ingresso sai no nome do comprador.
        for (ItemPedido i : itens) {
            if (i.getIngressos().size() != i.getQuantidade()) {
                i.getIngressos().clear();
                for (int k = 0; k < i.getQuantidade(); k++) {
                    i.adicionarIngresso(new Ingresso(null, cliente.getNomeCompleto(),
                            cliente.getCpf(), cliente.getDataNascimento()));
                }
            }
            for (Ingresso ingresso : i.getIngressos()) {
                // O id fica null até o banco gerar (por isso o QR nasce "ING-null-...").
                ingresso.gerarQRCode();
            }
        }
        enviarQRCodesPorEmail(); // Seq. 3.4
    }

    /** Caso de uso "Cancelar pedido": o cliente desiste antes de pagar. */
    public void cancelar() {
        // 📝 ANOTAÇÃO: só cancela enquanto AGUARDANDO_PAGAMENTO, porque nesse ponto
        // nada foi cobrado e o estoque ainda não foi baixado — basta mudar o status.
        // Cancelar um pedido APROVADO exigiria estornar o pagamento e devolver o
        // estoque ao lote; isso não está nos requisitos, então fica bloqueado.
        garantirStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        status = StatusPedido.CANCELADO;
    }

    // ===== Métodos auxiliares (privados) =====

    /** true se TODOS os lotes do pedido ainda têm a quantidade pedida. */
    private boolean estoqueSuficienteParaTodos() {
        // CORREÇÃO: soma por LOTE, não por item. Se o mesmo lote está em 2 itens
        // (3 + 3), o lote precisa ter 6, e não só 3 de cada vez.
        Map<LoteIngresso, Integer> totalPorLote = new HashMap<>();
        for (ItemPedido i : itens) {
            int jaSomado = totalPorLote.getOrDefault(i.getLoteIngresso(), 0);
            totalPorLote.put(i.getLoteIngresso(), jaSomado + i.getQuantidade());
        }
        for (Map.Entry<LoteIngresso, Integer> e : totalPorLote.entrySet()) {
            if (!e.getKey().temDisponibilidade(e.getValue())) return false;
        }
        return true;
    }

    /** Seq. 3.4 — e-mail SIMULADO (só imprime no console). */
    private void enviarQRCodesPorEmail() {
        System.out.println("[E-mail simulado] Para: " + cliente.getEmail());
        for (ItemPedido i : itens) {
            for (Ingresso ing : i.getIngressos()) {
                System.out.println("  QRCode: " + ing.getQrCode());
            }
        }
    }

    private void garantirStatus(StatusPedido esperado) {
        if (status != esperado) {
            throw new IllegalStateException("Operação inválida: pedido está " + status + ".");
        }
    }

    // ===== Getters / Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; } // preenchido pelo banco

    public LocalDate getDataCriacao() { return dataCriacao; }
    public StatusPedido getStatus() { return status; }
    public BigDecimal getSubtotalItens() { return subtotalItens; }
    public BigDecimal getTaxaConveniencia() { return taxaConveniencia; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public Cliente getCliente() { return cliente; }
    public Evento getEvento() { return evento; }
    public Pagamento getPagamento() { return pagamento; }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public void setStatus(StatusPedido status) {
        if (status == null) {
            throw new IllegalArgumentException("Status do pedido é obrigatório.");
        }
        this.status = status;
    }

    public void setTotais(BigDecimal subtotalItens, BigDecimal taxaConveniencia, BigDecimal valorTotal) {
        this.subtotalItens = subtotalItens != null ? subtotalItens : BigDecimal.ZERO;
        this.taxaConveniencia = taxaConveniencia != null ? taxaConveniencia : BigDecimal.ZERO;
        this.valorTotal = valorTotal != null ? valorTotal : BigDecimal.ZERO;
    }

    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

    public void restaurarItem(ItemPedido item) {
        if (item == null) {
            throw new IllegalArgumentException("Item não pode ser nulo.");
        }
        itens.add(item);
        calcularTotal();
    }

    /** Lista somente-leitura: itens só entram por adicionarItem() (composição). */
    public List<ItemPedido> getItens() { return Collections.unmodifiableList(itens); }

    @Override
    public String toString() {
        return "PedidoCompra{id=" + id + ", " + status + ", itens=" + itens.size()
                + ", total=R$ " + valorTotal + "}";
    }
}
