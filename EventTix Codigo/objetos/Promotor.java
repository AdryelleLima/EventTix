package objetos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Promotor extends Usuario {

    private String razaoSocial;
    private String cnpj;
    private final List<Evento> eventosCadastrados = new ArrayList<>();

    public Promotor(Long id, String email, String senha, String razaoSocial, String cnpj) {
        super(id, email, senha);
        if (razaoSocial == null || razaoSocial.isBlank()) {
            throw new IllegalArgumentException("Razão social é obrigatória.");
        }
        if (cnpj == null || cnpj.isBlank()) {
            throw new IllegalArgumentException("CNPJ é obrigatório.");
        }
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setRazaoSocial(String razaoSocial) {
        if (razaoSocial == null || razaoSocial.isBlank()) {
            throw new IllegalArgumentException("Razão social é obrigatória.");
        }
        this.razaoSocial = razaoSocial;
    }

    public void setCnpj(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            throw new IllegalArgumentException("CNPJ é obrigatório.");
        }
        this.cnpj = cnpj;
    }

    @Override
    public String getTipo() {
        return "PROMOTOR";
    }

    public List<Evento> getEventosCadastrados() {
        return Collections.unmodifiableList(eventosCadastrados);
    }

    /**
     * Cadastra um evento no catálogo do promotor e vincula a associação 'cadastra'.
     */
    public void cadastrarEvento(Evento evento) {
        if (evento == null) {
            throw new IllegalArgumentException("Evento não pode ser nulo.");
        }
        evento.setPromotor(this);
        if (!eventosCadastrados.contains(evento)) {
            eventosCadastrados.add(evento);
        }
        System.out.println("Evento cadastrado: " + evento.getTitulo() + " | Promotor: " + this.razaoSocial);
    }

    /**
     * Consulta vendas a partir dos pedidos recebidos, filtrando aqueles cujos itens
     * pertencem a lotes de eventos deste promotor e que estão APROVADOS.
     */
    public BigDecimal consultarVendas(List<PedidoCompra> pedidos) {
        BigDecimal totalVendido = BigDecimal.ZERO;

        if (pedidos == null || pedidos.isEmpty()) {
            System.out.println("Nenhuma venda encontrada para o promotor: " + this.razaoSocial);
            return totalVendido;
        }

        for (PedidoCompra pedido : pedidos) {
            if (pedido == null || pedido.getStatus() != StatusPedido.APROVADO) {
                continue;
            }

            for (ItemPedido item : pedido.getItens()) {
                LoteIngresso lote = item.getLoteIngresso();
                if (lote != null && pertenceAoPromotor(lote)) {
                    totalVendido = totalVendido.add(item.calcularSubtotal());
                }
            }
        }

        System.out.println("Promotor: " + this.razaoSocial + " | Total de vendas aprovadas: R$ " + totalVendido);
        return totalVendido;
    }

    public boolean pertenceAoPromotor(LoteIngresso lote) {
        if (lote == null) {
            return false;
        }
        for (Evento evento : eventosCadastrados) {
            if (evento.getLotes().contains(lote)) {
                return true;
            }
        }
        return false;
    }
}
