package daos;

import db.ConexaoMySQL;
import objetos.Promotor;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas agregadas (somas por lote, evento e promotor) feitas direto no SQL.
 * Usadas por "Consultar vendas" (promotor) e "Gerar relatorio financeiro" (administrador).
 * Regra do dominio mantida: so pedidos APROVADOS; a arrecadacao do promotor e a soma dos
 * subtotais dos itens (a taxa de conveniencia de 10% aparece separada).
 */
public class RelatorioDao {

    // ===== Vendas do promotor: uma linha por lote =====
    public static class LinhaVenda {
        public Long eventoId;
        public String evento;
        public LocalDateTime dataEvento;
        public int capacidade;
        public Long loteId;       // null se o evento ainda nao tem lotes
        public String lote;
        public BigDecimal precoBase;
        public int disponiveis;
        public int vendidos;
        public BigDecimal receita;
    }

    public List<LinhaVenda> vendasDoPromotor(Long promotorId) {
        String sql = "SELECT e.id AS evento_id, e.titulo, e.data_hora, e.capacidade_maxima, "
                + "l.id AS lote_id, l.nome AS lote, l.preco_base, l.quantidade_disponivel, "
                + "COALESCE(SUM(CASE WHEN p.status = 'APROVADO' THEN ip.quantidade END), 0) AS vendidos, "
                + "COALESCE(SUM(CASE WHEN p.status = 'APROVADO' THEN ip.subtotal END), 0) AS receita "
                + "FROM eventos e "
                + "LEFT JOIN lotes_ingresso l ON l.evento_id = e.id "
                + "LEFT JOIN itens_pedido ip ON ip.lote_ingresso_id = l.id "
                + "LEFT JOIN pedidos_compra p ON p.id = ip.pedido_compra_id "
                + "WHERE e.promotor_id = ? "
                + "GROUP BY e.id, e.titulo, e.data_hora, e.capacidade_maxima, l.id, l.nome, l.preco_base, l.quantidade_disponivel "
                + "ORDER BY e.data_hora, e.id, l.id";
        List<LinhaVenda> linhas = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            try (PreparedStatement stm = conexao.getConnection().prepareStatement(sql)) {
                stm.setLong(1, promotorId);
                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        LinhaVenda v = new LinhaVenda();
                        v.eventoId = rs.getLong("evento_id");
                        v.evento = rs.getString("titulo");
                        v.dataEvento = rs.getObject("data_hora", LocalDateTime.class);
                        v.capacidade = rs.getInt("capacidade_maxima");
                        long loteId = rs.getLong("lote_id");
                        v.loteId = rs.wasNull() ? null : loteId;
                        v.lote = rs.getString("lote");
                        v.precoBase = rs.getBigDecimal("preco_base");
                        v.disponiveis = rs.getInt("quantidade_disponivel");
                        v.vendidos = rs.getInt("vendidos");
                        v.receita = rs.getBigDecimal("receita");
                        linhas.add(v);
                    }
                }
            }
            return linhas;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar vendas: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    // ===== Relatorio financeiro: uma linha por promotor + evento no periodo =====
    public static class LinhaFinanceira {
        public Long promotorId;
        public String razaoSocial;
        public String cnpj;
        public Long eventoId;
        public String evento;
        public int pedidos;
        public int ingressos;
        public BigDecimal subtotal;  // arrecadacao do promotor
        public BigDecimal taxa;      // taxa de conveniencia (10%)
        public BigDecimal total;     // pago pelos clientes
    }

    /** @param promotorId null para todos os promotores */
    public List<LinhaFinanceira> relatorioFinanceiro(LocalDate inicio, LocalDate fim, Long promotorId) {
        String sql = "SELECT pr.id AS promotor_id, pr.razao_social, pr.cnpj, e.id AS evento_id, e.titulo, "
                + "COUNT(*) AS pedidos, SUM(x.qtd) AS ingressos, "
                + "SUM(x.subtotal_itens) AS subtotal, SUM(x.taxa_conveniencia) AS taxa, SUM(x.valor_total) AS total "
                + "FROM (SELECT p.id, p.evento_id, p.subtotal_itens, p.taxa_conveniencia, p.valor_total, "
                + "        (SELECT COALESCE(SUM(ip.quantidade), 0) FROM itens_pedido ip WHERE ip.pedido_compra_id = p.id) AS qtd "
                + "      FROM pedidos_compra p "
                + "      WHERE p.status = 'APROVADO' AND p.data_criacao BETWEEN ? AND ?) x "
                + "JOIN eventos e ON e.id = x.evento_id "
                + "JOIN promotores pr ON pr.id = e.promotor_id "
                + (promotorId != null ? "WHERE pr.id = ? " : "")
                + "GROUP BY pr.id, pr.razao_social, pr.cnpj, e.id, e.titulo "
                + "ORDER BY pr.razao_social, pr.id, e.titulo";
        List<LinhaFinanceira> linhas = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            try (PreparedStatement stm = conexao.getConnection().prepareStatement(sql)) {
                stm.setDate(1, Date.valueOf(inicio));
                stm.setDate(2, Date.valueOf(fim));
                if (promotorId != null) {
                    stm.setLong(3, promotorId);
                }
                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        LinhaFinanceira f = new LinhaFinanceira();
                        f.promotorId = rs.getLong("promotor_id");
                        f.razaoSocial = rs.getString("razao_social");
                        f.cnpj = rs.getString("cnpj");
                        f.eventoId = rs.getLong("evento_id");
                        f.evento = rs.getString("titulo");
                        f.pedidos = rs.getInt("pedidos");
                        f.ingressos = rs.getInt("ingressos");
                        f.subtotal = rs.getBigDecimal("subtotal");
                        f.taxa = rs.getBigDecimal("taxa");
                        f.total = rs.getBigDecimal("total");
                        linhas.add(f);
                    }
                }
            }
            return linhas;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao gerar relatório financeiro: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    /** Todos os promotores, para o filtro do relatorio. */
    public List<Promotor> listarPromotores() {
        String sql = "SELECT u.id, u.email, u.senha, p.razao_social, p.cnpj "
                + "FROM promotores p JOIN usuarios u ON u.id = p.id ORDER BY p.razao_social";
        List<Promotor> lista = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            try (PreparedStatement stm = conexao.getConnection().prepareStatement(sql);
                 ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Promotor(rs.getLong("id"), rs.getString("email"), rs.getString("senha"),
                            rs.getString("razao_social"), rs.getString("cnpj")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar promotores: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
}
