<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="daos.IngressoDao, daos.PedidoCompraDao, objetos.*, web.Util" %>
<%
  // Caso de uso "Imprimir ingresso no totem": marca o ingresso como impresso.
  if ("POST".equalsIgnoreCase(request.getMethod()) && session.getAttribute("usuario") instanceof Cliente) {
    Cliente cliente = (Cliente) session.getAttribute("usuario");
    Long pedidoId = Util.paraLong(request.getParameter("pedido"));
    Long ingressoId = Util.paraLong(request.getParameter("ingresso"));
    PedidoCompra pedido = pedidoId == null ? null : new PedidoCompraDao().buscarPorId(pedidoId);
    if (pedido != null && pedido.getCliente().getId().equals(cliente.getId())
        && pedido.getStatus() == StatusPedido.APROVADO) {
      for (ItemPedido it : pedido.getItens()) {
        for (Ingresso ing : it.getIngressos()) {
          if (ing.getId().equals(ingressoId) && !ing.isImpresso()) {
            ing.imprimirTotem();
            new IngressoDao().atualizarEstado(ing);
          }
        }
      }
    }
    response.sendRedirect("pedido.jsp?id=" + pedidoId);
    return;
  }
  response.sendRedirect("index.jsp");
%>
