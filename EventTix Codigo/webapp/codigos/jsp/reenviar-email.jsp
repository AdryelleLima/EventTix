<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="daos.PedidoCompraDao, objetos.*, web.EmailService, web.Util" %>
<%
  // Reenvia os QR Codes de um pedido aprovado para o e-mail do comprador.
  Long pedidoId = Util.paraLong(request.getParameter("pedido"));
  if ("POST".equalsIgnoreCase(request.getMethod()) && session.getAttribute("usuario") instanceof Cliente && pedidoId != null) {
    Cliente cliente = (Cliente) session.getAttribute("usuario");
    PedidoCompra pedido = new PedidoCompraDao().buscarPorId(pedidoId);
    if (pedido != null && pedido.getCliente().getId().equals(cliente.getId())
        && pedido.getStatus() == StatusPedido.APROVADO) {
      EmailService.enviarQrCodesAsync(pedido);
    }
    response.sendRedirect("pedido.jsp?id=" + pedidoId);
    return;
  }
  response.sendRedirect("index.jsp");
%>
