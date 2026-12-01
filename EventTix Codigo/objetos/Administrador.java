package objetos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Administrador extends Usuario {

    private String login;

    public Administrador(Long id, String email, String senha, String login) {
        super(id, email, senha);
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Login é obrigatório.");
        }
        this.login = login;
    }

    public String getLogin() {
        return login;
    }

    @Override
    public String getTipo() {
        return "ADMINISTRADOR";
    }

    /**
     * Gera o relatório financeiro filtrando pedidos APROVADOS do promotor informado
     * dentro do semestre (1 = Jan-Jun, 2 = Jul-Dez) do ano especificado.
     */
    public BigDecimal gerarRelatorioFinanceiro(Promotor promotor, int ano, int semestre, List<PedidoCompra> pedidos) {
        if (promotor == null) {
            throw new IllegalArgumentException("Promotor é obrigatório para gerar o relatório.");
        }
        if (semestre != 1 && semestre != 2) {
            throw new IllegalArgumentException("O semestre deve ser 1 (Jan-Jun) ou 2 (Jul-Dez).");
        }

        LocalDate dataInicio = (semestre == 1)
                ? LocalDate.of(ano, 1, 1)
                : LocalDate.of(ano, 7, 1);

        LocalDate dataFim = (semestre == 1)
                ? LocalDate.of(ano, 6, 30)
                : LocalDate.of(ano, 12, 31);

        BigDecimal totalArrecadado = BigDecimal.ZERO;

        if (pedidos != null) {
            for (PedidoCompra pedido : pedidos) {
                if (pedido == null || pedido.getStatus() != StatusPedido.APROVADO) {
                    continue;
                }

                LocalDate dataPedido = pedido.getDataCriacao();
                boolean dentroDoPeriodo = dataPedido != null
                        && !dataPedido.isBefore(dataInicio)
                        && !dataPedido.isAfter(dataFim);

                if (!dentroDoPeriodo) {
                    continue;
                }

                for (ItemPedido item : pedido.getItens()) {
                    LoteIngresso lote = item.getLoteIngresso();
                    if (lote != null && promotor.pertenceAoPromotor(lote)) {
                        totalArrecadado = totalArrecadado.add(item.calcularSubtotal());
                    }
                }
            }
        }

        System.out.println("=== RELATÓRIO FINANCEIRO ===");
        System.out.println("Administrador: " + this.login);
        System.out.println("Promotor: " + promotor.getRazaoSocial() + " (" + promotor.getCnpj() + ")");
        System.out.println("Período: " + semestre + "º Semestre/" + ano + " (" + dataInicio + " a " + dataFim + ")");
        System.out.println("Total Arrecadado: R$ " + totalArrecadado);

        return totalArrecadado;
    }
}
