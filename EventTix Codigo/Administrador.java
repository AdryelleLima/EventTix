import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Administrador extends Usuario {
    private String login;

    public Administrador(Long id, String email, String senha, String login) {
        super(id, email, senha);
        this.login = login;
    }
    public String getLogin() {
        return login;
    } 

    public BigDecimal gerarRelatorioFinanceiro(Promotor promotor, int ano, int semestre, List<PedidoCompra> pedidos) {
        // 1. Validação básica do semestre
        if (semestre != 1 && semestre != 2) {
            throw new IllegalArgumentException("O semestre deve ser 1 (Jan-Jun) ou 2 (Jul-Dez).");
        }

        // 2. Definição do intervalo de datas do semestre
        LocalDate dataInicio = (semestre == 1) ? LocalDate.of(ano, 1, 1) : LocalDate.of(ano, 7, 1);
        LocalDate dataFim = (semestre == 1) ? LocalDate.of(ano, 6, 30) : LocalDate.of(ano, 12, 31);

        BigDecimal totalArrecadado = BigDecimal.ZERO;

        // 3. TODO: Implementar a lógica de filtragem e soma na integração:
        // - Percorrer a lista de pedidos (ou eventos do promotor)
        // - Filtrar apenas pedidos com status == StatusPedido.APROVADO
        // - Verificar se a dataCriacao do pedido está entre dataInicio e dataFim
        // - Verificar se os itens do pedido pertencem a lotes de eventos cadastrados pelo 'promotor' informado
        // - Somar os valores (subtotais dos itens) em 'totalArrecadado'

        System.out.println("Relatório Financeiro - Promotor: " + promotor.getRazaoSocial());
        System.out.println("Período: " + semestre + "º Semestre de " + ano);
        System.out.println("Total Arrecadado: R$ " + totalArrecadado);

        return totalArrecadado;
    }
};