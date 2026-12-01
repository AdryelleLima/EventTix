package testes;

import daos.AdministradorDao;
import daos.ClienteDao;
import daos.EventoDao;
import daos.IngressoDao;
import daos.LoteIngressoDao;
import daos.PagamentoDao;
import daos.PedidoCompraDao;
import daos.PromotorDao;
import objetos.Administrador;
import objetos.Cliente;
import objetos.Evento;
import objetos.Ingresso;
import objetos.LoteIngresso;
import objetos.ModalidadePagamento;
import objetos.Pagamento;
import objetos.PedidoCompra;
import objetos.Promotor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class TesteSistemaEventTix {

    public static void main(String[] args) {
        // Sufixo único para evitar conflito de UNIQUE (e-mail, CPF, CNPJ, login) ao rodar o teste mais de uma vez
        String sufixo = String.valueOf(System.currentTimeMillis());

        // CNPJ (14 dígitos) e CPF (11 dígitos) também têm UNIQUE: derivados do sufixo para não repetir.
        String d14 = String.format("%014d", Long.parseLong(sufixo) % 100000000000000L);
        String cnpj = d14.substring(0, 2) + "." + d14.substring(2, 5) + "." + d14.substring(5, 8)
                + "/" + d14.substring(8, 12) + "-" + d14.substring(12);
        String d11 = String.format("%011d", Long.parseLong(sufixo) % 100000000000L);
        String cpf = d11.substring(0, 3) + "." + d11.substring(3, 6) + "." + d11.substring(6, 9)
                + "-" + d11.substring(9);

        PromotorDao promotorDao = new PromotorDao();
        AdministradorDao administradorDao = new AdministradorDao();
        ClienteDao clienteDao = new ClienteDao();
        EventoDao eventoDao = new EventoDao();
        LoteIngressoDao loteDao = new LoteIngressoDao();
        PedidoCompraDao pedidoDao = new PedidoCompraDao();
        PagamentoDao pagamentoDao = new PagamentoDao();
        IngressoDao ingressoDao = new IngressoDao();

        // 1. Cadastrar Promotor, Administrador e Cliente
        Promotor promotor = new Promotor(
                null,
                "promotor_" + sufixo + "@eventtix.com",
                "123456",
                "Produtora Sul Eventos LTDA",
                cnpj
        );
        promotorDao.inserir(promotor);
        System.out.println("Promotor inserido com ID: " + promotor.getId());

        Administrador admin = new Administrador(
                null,
                "admin_" + sufixo + "@eventtix.com",
                "admin123",
                "admin_" + sufixo
        );
        administradorDao.inserir(admin);
        System.out.println("Administrador inserido com ID: " + admin.getId());

        Cliente cliente = new Cliente(
                null,
                "cliente_" + sufixo + "@eventtix.com",
                "senha123",
                "Mariana Souza",
                cpf,
                "(47) 99999-0000",
                LocalDate.of(1998, 5, 15)
        );
        clienteDao.inserir(cliente);
        System.out.println("Cliente inserido com ID: " + cliente.getId());

        // 2. Criar Evento e Lotes de Ingresso
        Evento evento = new Evento(
                null,
                "Festival de Verão " + sufixo,
                LocalDate.of(2026, 12, 20),
                "Parque Vila Germânica",
                500,
                18
        );
        evento.setPromotor(promotor);
        eventoDao.inserir(evento);

        LoteIngresso lotePista = new LoteIngresso(null, "1º Lote Pista", new BigDecimal("120.00"), 50);
        loteDao.inserir(lotePista, evento.getId());
        evento.adicionarLote(lotePista);

        System.out.println("Evento inserido com ID: " + evento.getId() + " | Lote ID: " + lotePista.getId());

        // 3. Criar PedidoCompra, adicionar item, pagar e aprovar
        PedidoCompra pedido = new PedidoCompra(cliente, evento);
        pedido.adicionarItem(lotePista, 2);
        boolean pago = pedido.pagar(ModalidadePagamento.PIX);
        System.out.println("Pagamento aprovado? " + pago + " | Status pedido: " + pedido.getStatus());

        pedidoDao.inserir(pedido);
        loteDao.atualizarQuantidadeDisponivel(lotePista);
        System.out.println("Pedido salvo com ID: " + pedido.getId() + " | Estoque restante do lote: " + lotePista.getQuantidadeDisponivel());

        // 4. Salvar Pagamento vinculado ao PedidoCompra
        Pagamento pagamento = pedido.getPagamento();
        if (pagamento != null) {
            pagamentoDao.inserir(pagamento, pedido.getId());
            System.out.println("Pagamento salvo com ID: " + pagamento.getId() + " | Status: " + pagamento.getStatusTransacao());
        }

        // 5. Consultas de verificação no banco
        Evento eventoBuscado = eventoDao.buscarPorId(evento.getId());
        System.out.println("Evento buscado: " + (eventoBuscado != null ? eventoBuscado.getTitulo() : "não encontrado"));

        List<LoteIngresso> lotesDoEvento = loteDao.listarPorEvento(evento.getId());
        System.out.println("Quantidade de lotes no banco para o evento: " + lotesDoEvento.size());

        List<Ingresso> ingressosDoLote = ingressoDao.listarPorLote(lotePista.getId());
        System.out.println("Quantidade de ingressos gerados no lote: " + ingressosDoLote.size());
        for (Ingresso ing : ingressosDoLote) {
            System.out.println("  -> Ingresso ID " + ing.getId() + " | QR: " + ing.getQrCode() + " | Impresso: " + ing.isImpresso());
        }

        Pagamento pagamentoBuscado = pagamentoDao.buscarPorPedido(pedido.getId());
        System.out.println("Pagamento buscado por pedido: " + pagamentoBuscado);
    }
}