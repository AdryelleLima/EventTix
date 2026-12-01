<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, daos.PedidoCompraDao, objetos.*, web.Util" %>
<%
  if (!(session.getAttribute("usuario") instanceof Cliente)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Cliente cliente = (Cliente) session.getAttribute("usuario");
  List<PedidoCompra> pedidos = new PedidoCompraDao().listarPorCliente(cliente.getId());
  request.setAttribute("titulo", "Meus pedidos");
%>
<%@ include file="_topo.jspf" %>
<h1>Meus pedidos</h1>
<p class="sub">Acompanhe suas compras e acesse seus ingressos.</p>
<% if (pedidos.isEmpty()) { %>
  <div class="aviso">Você ainda não fez nenhuma compra. <a href="index.jsp">Ver eventos</a></div>
<% } else { %>
  <table>
    <tr><th>#</th><th>Evento</th><th>Data do pedido</th><th>Total</th><th>Status</th><th></th></tr>
    <% for (PedidoCompra p : pedidos) { %>
      <tr>
        <td><%= p.getId() %></td>
        <td><%= Util.esc(p.getEvento().getTitulo()) %></td>
        <td><%= Util.data(p.getDataCriacao()) %></td>
        <td class="preco"><%= Util.moeda(p.getValorTotal()) %></td>
        <td><span class="selo status <%= p.getStatus().name().toLowerCase() %>"><%= p.getStatus().name().replace('_', ' ') %></span></td>
        <td><a href="pedido.jsp?id=<%= p.getId() %>">Abrir</a></td>
      </tr>
    <% } %>
  </table>
<% } %>
<%@ include file="_rodape.jspf" %>
