package daos;

import db.ConexaoMySQL;
import objetos.Cliente;
import objetos.Evento;
import objetos.Ingresso;
import objetos.ItemPedido;
import objetos.LoteIngresso;
import objetos.PedidoCompra;
import objetos.StatusPedido;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoCompraDao {

    private final ClienteDao clienteDao = new ClienteDao();
    private final EventoDao eventoDao = new EventoDao();
    private final LoteIngressoDao loteIngressoDao = new LoteIngressoDao();
    private final IngressoDao ingressoDao = new IngressoDao();
    private final PagamentoDao pagamentoDao = new PagamentoDao();

    public void inserir(PedidoCompra pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("O objeto pedido de compra não pode ser nulo.");
        }
        if (pedido.getCliente() == null || pedido.getCliente().getId() == null) {
            throw new IllegalArgumentException("O pedido precisa ter um cliente persistido (com ID).");
        }
        if (pedido.getEvento() == null || pedido.getEvento().getId() == null) {
            throw new IllegalArgumentException("O pedido precisa ter um evento persistido (com ID).");
        }

        String sqlPedido = "INSERT INTO pedidos_compra (" +
                "data_criacao, status, subtotal_itens, taxa_conveniencia, valor_total, cliente_id, evento_id" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?)";

        String sqlItem = "INSERT INTO itens_pedido (" +
                "pedido_compra_id, lote_ingresso_id, quantidade, subtotal" +
                ") VALUES (?, ?, ?, ?)";

        String sqlIngresso = "INSERT INTO ingressos (" +
                "qr_code, impresso, utilizado, nome_participante, cpf_participante, data_nasc_participante, lote_ingresso_id, item_pedido_id" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlAtualizarQr = "UPDATE ingressos SET qr_code = ? WHERE id = ?";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection con = conexao.getConnection();
            con.setAutoCommit(false);

            try {
                // 1. Garante totais calculados e insere o pedido
                pedido.calcularTotal();

                try (PreparedStatement stmPedido = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    stmPedido.setDate(1, pedido.getDataCriacao() != null
                            ? Date.valueOf(pedido.getDataCriacao())
                            : Date.valueOf(LocalDate.now()));
                    stmPedido.setString(2, pedido.getStatus().name());
                    stmPedido.setBigDecimal(3, pedido.getSubtotalItens());
                    stmPedido.setBigDecimal(4, pedido.getTaxaConveniencia());
                    stmPedido.setBigDecimal(5, pedido.getValorTotal());
                    stmPedido.setLong(6, pedido.getCliente().getId());
                    stmPedido.setLong(7, pedido.getEvento().getId());

                    int linhas = stmPedido.executeUpdate();
                    if (linhas == 0) {
                        throw new SQLException("Falha ao inserir pedido de compra.");
                    }

                    try (ResultSet keysPedido = stmPedido.getGeneratedKeys()) {
                        if (keysPedido.next()) {
                            pedido.setId(keysPedido.getLong(1));
                        } else {
                            throw new SQLException("Não foi possível obter o ID gerado para o pedido.");
                        }
                    }
                }

                // 2. Insere os itens do pedido e, se houver, os ingressos gerados
                try (PreparedStatement stmItem = con.prepareStatement(sqlItem, Statement.RETURN_GENERATED_KEYS);
                     PreparedStatement stmIngresso = con.prepareStatement(sqlIngresso, Statement.RETURN_GENERATED_KEYS);
                     PreparedStatement stmQr = con.prepareStatement(sqlAtualizarQr)) {

                    for (ItemPedido item : pedido.getItens()) {
                        LoteIngresso lote = item.getLoteIngresso();
                        if (lote == null || lote.getId() == null) {
                            throw new SQLException("Item do pedido possui lote sem ID persistido.");
                        }

                        stmItem.setLong(1, pedido.getId());
                        stmItem.setLong(2, lote.getId());
                        stmItem.setInt(3, item.getQuantidade());
                        stmItem.setBigDecimal(4, item.calcularSubtotal());
                        stmItem.executeUpdate();

                        Long itemPedidoId = null;
                        try (ResultSet keysItem = stmItem.getGeneratedKeys()) {
                            if (keysItem.next()) {
                                itemPedidoId = keysItem.getLong(1);
                                item.setId(itemPedidoId); // requer setId(Long) em ItemPedido, se existir
                            }
                        }

                        for (Ingresso ingresso : item.getIngressos()) {
                            stmIngresso.setString(1, ingresso.getQrCode());
                            stmIngresso.setBoolean(2, ingresso.isImpresso());
                            stmIngresso.setBoolean(3, ingresso.isUtilizado());
                            stmIngresso.setString(4, ingresso.getNomeParticipante());
                            stmIngresso.setString(5, ingresso.getCpfParticipante());
                            stmIngresso.setDate(6, ingresso.getDataNascParticipante() != null
                                    ? Date.valueOf(ingresso.getDataNascParticipante())
                                    : null);
                            stmIngresso.setLong(7, lote.getId());
                            stmIngresso.setLong(8, itemPedidoId);
                            stmIngresso.executeUpdate();

                            try (ResultSet keysIng = stmIngresso.getGeneratedKeys()) {
                                if (keysIng.next()) {
                                    Long ingId = keysIng.getLong(1);
                                    ingresso.setId(ingId);
                                    // Se o QR foi gerado antes de ter ID, atualiza para refletir o ID real
                                    if (ingresso.getQrCode() != null && ingresso.getQrCode().startsWith("ING-null-")) {
                                        String novoQr = ingresso.getQrCode().replace("ING-null-", "ING-" + ingId + "-");
                                        ingresso.setQrCode(novoQr);
                                        stmQr.setString(1, novoQr);
                                        stmQr.setLong(2, ingId);
                                        stmQr.executeUpdate();
                                    }
                                }
                            }
                        }
                    }
                }

                con.commit();
            } catch (RuntimeException | SQLException e) {
                try {
                    // Desfaz pedido, itens e ingressos caso qualquer etapa falhe, evitando dados parciais no banco.
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw new RuntimeException("Erro ao inserir pedido de compra (transação revertida): " + e.getMessage(), e);
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Erro ao restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro de conexão ao inserir pedido de compra: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public PedidoCompra buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do pedido de compra não pode ser nulo.");
        }

        String sqlPedido = "SELECT id, data_criacao, status, subtotal_itens, taxa_conveniencia, valor_total, cliente_id, evento_id " +
                "FROM pedidos_compra WHERE id = ?";

        String sqlItens = "SELECT id, lote_ingresso_id, quantidade, subtotal " +
                "FROM itens_pedido WHERE pedido_compra_id = ? ORDER BY id";

        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();

            try (PreparedStatement stmPedido = conn.prepareStatement(sqlPedido)) {
                stmPedido.setLong(1, id);

                try (ResultSet rs = stmPedido.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }

                    Long pedidoId = rs.getLong("id");
                    LocalDate dataCriacao = rs.getDate("data_criacao") != null
                            ? rs.getDate("data_criacao").toLocalDate()
                            : null;
                    StatusPedido status = StatusPedido.valueOf(rs.getString("status"));
                    BigDecimal subtotalItens = rs.getBigDecimal("subtotal_itens");
                    BigDecimal taxaConveniencia = rs.getBigDecimal("taxa_conveniencia");
                    BigDecimal valorTotal = rs.getBigDecimal("valor_total");
                    Long clienteId = rs.getLong("cliente_id");
                    Long eventoId = rs.getLong("evento_id");

                    Cliente cliente = clienteDao.buscarPorId(clienteId);
                    Evento evento = eventoDao.buscarPorId(eventoId);

                    if (cliente == null || evento == null) {
                        throw new SQLException("Pedido possui cliente ou evento inexistente.");
                    }

                    PedidoCompra pedido = new PedidoCompra(cliente, evento, true);
                    pedido.setId(pedidoId);
                    pedido.setDataCriacao(dataCriacao);
                    pedido.setStatus(status);
                    pedido.setTotais(subtotalItens, taxaConveniencia, valorTotal);
                    pedido.setPagamento(pagamentoDao.buscarPorPedido(pedidoId));

                    try (PreparedStatement stmItens = conn.prepareStatement(sqlItens)) {
                        stmItens.setLong(1, pedidoId);
                        try (ResultSet rsItens = stmItens.executeQuery()) {
                            while (rsItens.next()) {
                                Long itemId = rsItens.getLong("id");
                                Long loteId = rsItens.getLong("lote_ingresso_id");
                                int quantidade = rsItens.getInt("quantidade");
                                LoteIngresso lote = loteIngressoDao.buscarPorId(loteId);
                                if (lote == null) {
                                    throw new SQLException("Item do pedido referencia lote inexistente.");
                                }
                                if (!evento.getLotes().contains(lote)) {
                                    evento.adicionarLote(lote);
                                }

                                ItemPedido item = new ItemPedido(lote, quantidade);
                                item.setId(itemId);
                                for (Ingresso ingresso : ingressoDao.listarPorItemPedido(itemId)) {
                                    item.adicionarIngresso(ingresso);
                                }
                                pedido.restaurarItem(item);
                            }
                        }
                    }

                    pedido.setTotais(subtotalItens, taxaConveniencia, valorTotal);
                    return pedido;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pedido de compra por ID: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    public List<PedidoCompra> listarTodos() {
        String sql = "SELECT id FROM pedidos_compra ORDER BY id";
        List<PedidoCompra> pedidos = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();
            try (PreparedStatement stm = conn.prepareStatement(sql);
                 ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    PedidoCompra p = buscarPorId(rs.getLong("id"));
                    if (p != null) {
                        pedidos.add(p);
                    }
                }
            }
            return pedidos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos de compra: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }

    /** Pedidos de um cliente, do mais recente para o mais antigo. */
    public List<PedidoCompra> listarPorCliente(Long clienteId) {
        if (clienteId == null) {
            throw new IllegalArgumentException("O ID do cliente não pode ser nulo.");
        }
        String sql = "SELECT id FROM pedidos_compra WHERE cliente_id = ? ORDER BY id DESC";
        List<Long> ids = new ArrayList<>();
        ConexaoMySQL conexao = new ConexaoMySQL();
        try {
            try (PreparedStatement stm = conexao.getConnection().prepareStatement(sql)) {
                stm.setLong(1, clienteId);
                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        ids.add(rs.getLong("id"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos do cliente: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
        List<PedidoCompra> pedidos = new ArrayList<>();
        for (Long id : ids) {
            PedidoCompra p = buscarPorId(id);
            if (p != null) {
                pedidos.add(p);
            }
        }
        return pedidos;
    }

    public void atualizarStatus(Long pedidoId, StatusPedido novoStatus) {
        if (pedidoId == null || novoStatus == null) {
            throw new IllegalArgumentException("ID do pedido e novo status são obrigatórios.");
        }

        String sql = "UPDATE pedidos_compra SET status = ? WHERE id = ?";
        ConexaoMySQL conexao = new ConexaoMySQL();

        try {
            Connection conn = conexao.getConnection();
            try (PreparedStatement stm = conn.prepareStatement(sql)) {
                stm.setString(1, novoStatus.name());
                stm.setLong(2, pedidoId);
                stm.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status do pedido: " + e.getMessage(), e);
        } finally {
            conexao.desconectar();
        }
    }
}
