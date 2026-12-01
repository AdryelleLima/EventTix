package web;

import daos.EventoDao;
import daos.LoteIngressoDao;
import daos.PagamentoDao;
import daos.PedidoCompraDao;
import objetos.Cliente;
import objetos.DadosCartao;
import objetos.Evento;
import objetos.Ingresso;
import objetos.ItemPedido;
import objetos.LoteIngresso;
import objetos.ModalidadePagamento;
import objetos.PedidoCompra;
import objetos.StatusPedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Orquestra o fluxo do diagrama de sequencia "Compra de Ingressos":
 * criarPedido -> adicionarItem -> pagar -> salvar (pedido, estoque, pagamento).
 * As regras (idade, estoque, taxa de 10%) continuam dentro de PedidoCompra.
 */
public class CompraService {

    private static final LoteIngressoDao loteDao = new LoteIngressoDao();

    /** Carrega o evento ja com seus lotes (o PedidoCompra exige que o lote pertenca ao evento). */
    public static Evento carregarEvento(Long eventoId) {
        Evento evento = new EventoDao().buscarPorId(eventoId);
        if (evento != null) {
            for (LoteIngresso lote : loteDao.listarPorEvento(eventoId)) {
                evento.adicionarLote(lote);
            }
        }
        return evento;
    }

    /**
     * Monta o pedido (sem pagar). Lanca IllegalStateException se a idade nao permite
     * ou se faltar estoque, e IllegalArgumentException se nao houver nenhum item.
     */
    public static PedidoCompra montar(Cliente cliente, Long eventoId, Map<Long, Integer> quantidadesPorLote) {
        return montar(cliente, eventoId, quantidadesPorLote, null);
    }

    /** Converte os participantes digitados em Ingressos (data invalida vira erro amigavel). */
    private static List<Ingresso> paraIngressos(List<Participante> participantes) {
        List<Ingresso> lista = new ArrayList<>();
        for (Participante p : participantes) {
            lista.add(new Ingresso(null, p.nome, p.cpf, Util.paraData(p.nascimento)));
        }
        return lista;
    }

    /**
     * Igual a montar(...), e se vierem participantes tambem executa "informar participantes"
     * (valida CPF e idade de cada um contra a classificacao do evento).
     */
    public static PedidoCompra montar(Cliente cliente, Long eventoId, Map<Long, Integer> quantidadesPorLote,
                                      List<Participante> participantes) {
        Evento evento = carregarEvento(eventoId);
        if (evento == null) {
            throw new IllegalArgumentException("Evento não encontrado.");
        }
        PedidoCompra pedido = new PedidoCompra(cliente, evento); // valida a idade (break do diagrama)
        for (LoteIngresso lote : evento.getLotes()) {
            Integer qtd = quantidadesPorLote.get(lote.getId());
            if (qtd != null && qtd > 0) {
                pedido.adicionarItem(lote, qtd);               // valida o estoque (break do diagrama)
            }
        }
        if (pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("Escolha pelo menos um ingresso.");
        }
        if (participantes != null) {
            pedido.informarParticipantes(paraIngressos(participantes));
        }
        return pedido;
    }

    /**
     * Paga e grava a compra. O estoque e baixado no banco de forma atomica; se algo falhar
     * depois, o estoque baixado e devolvido.
     */
    public static PedidoCompra finalizar(Cliente cliente, Long eventoId,
                                         Map<Long, Integer> quantidadesPorLote,
                                         List<Participante> participantes, ModalidadePagamento modalidade,
                                         DadosCartao cartao) {
        PedidoCompra pedido = montar(cliente, eventoId, quantidadesPorLote, participantes);
        pedido.pagar(modalidade, cartao); // aprova (gera ingressos) ou recusa (CANCELADO)

        List<ItemPedido> baixados = new ArrayList<>();
        try {
            if (pedido.getStatus() == StatusPedido.APROVADO) {
                for (ItemPedido item : pedido.getItens()) {
                    Long loteId = item.getLoteIngresso().getId();
                    if (!loteDao.baixarEstoque(loteId, item.getQuantidade())) {
                        throw new IllegalStateException("O lote " + item.getLoteIngresso().getNome()
                                + " esgotou enquanto você finalizava. Nada foi cobrado.");
                    }
                    baixados.add(item);
                }
            }
            new PedidoCompraDao().inserir(pedido);
            if (pedido.getPagamento() != null) {
                new PagamentoDao().inserir(pedido.getPagamento(), pedido.getId());
            }
            if (pedido.getStatus() == StatusPedido.APROVADO) {
                // Seq. 4.6 — enviar(QRCodes) por e-mail. Em segundo plano: se falhar, a compra segue aprovada.
                EmailService.enviarQrCodesAsync(pedido);
            }
            return pedido;
        } catch (RuntimeException e) {
            for (ItemPedido item : baixados) {
                loteDao.reporEstoque(item.getLoteIngresso().getId(), item.getQuantidade());
            }
            if (pedido.getId() != null) {
                new PedidoCompraDao().atualizarStatus(pedido.getId(), StatusPedido.CANCELADO);
            }
            throw e;
        }
    }
}
