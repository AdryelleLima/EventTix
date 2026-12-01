<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="daos.PedidoCompraDao, objetos.*, web.EmailService, web.Qr, web.Util" %>
<%
  if (!(session.getAttribute("usuario") instanceof Cliente)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Cliente cliente = (Cliente) session.getAttribute("usuario");
  Long id = Util.paraLong(request.getParameter("id"));
  PedidoCompra pedido = id == null ? null : new PedidoCompraDao().buscarPorId(id);
  // So o dono do pedido pode ver
  if (pedido == null || !pedido.getCliente().getId().equals(cliente.getId())) {
    response.sendRedirect("meus-pedidos.jsp");
    return;
  }
  boolean aprovado = pedido.getStatus() == StatusPedido.APROVADO;
  request.setAttribute("titulo", "Pedido #" + pedido.getId());
%>
<%@ include file="_topo.jspf" %>
<h1>Pedido #<%= pedido.getId() %>
  <span class="selo status <%= pedido.getStatus().name().toLowerCase() %>"><%= pedido.getStatus().name().replace('_', ' ') %></span>
</h1>
<p class="sub"><%= Util.esc(pedido.getEvento().getTitulo()) %> · <%= Util.dataHora(pedido.getEvento().getDataHora()) %>
  · 📍 <%= Util.esc(pedido.getEvento().getLocal()) %> · Pedido em <%= Util.data(pedido.getDataCriacao()) %></p>

<% if (aprovado) {
     String statusEmail = EmailService.statusDoPedido(pedido.getId());
     boolean enviando = statusEmail != null && statusEmail.startsWith("Enviando");
     boolean falhou = statusEmail != null && statusEmail.startsWith("Falhou"); %>
  <div class="aviso ok">Pagamento aprovado! Seus ingressos estão abaixo.</div>
  <div class="aviso <%= falhou ? "erro" : "" %>">
    📧 <b>E-mail com os QR Codes:</b>
    <%= statusEmail != null ? Util.esc(statusEmail) : "sem registro de envio nesta sessão do servidor." %>
    <% if (!enviando) { %>
      <form method="post" action="reenviar-email.jsp" class="em-linha">
        <input type="hidden" name="pedido" value="<%= pedido.getId() %>">
        <button type="submit" class="sec">Reenviar para <%= Util.esc(cliente.getEmail()) %></button>
      </form>
    <% } %>
  </div>
  <% if (enviando) { %><script>setTimeout(function () { location.reload(); }, 3000);</script><% } %>
<% } %>
<% if (pedido.getStatus() == StatusPedido.CANCELADO) { %><div class="aviso erro">Este pedido foi cancelado. Nada foi cobrado.</div><% } %>

<table>
  <tr><th>Lote</th><th>Qtd</th><th>Subtotal</th></tr>
  <% for (ItemPedido it : pedido.getItens()) { %>
    <tr><td><%= Util.esc(it.getLoteIngresso().getNome()) %></td><td><%= it.getQuantidade() %></td><td><%= Util.moeda(it.getSubtotal()) %></td></tr>
  <% } %>
</table>
<table class="totais">
  <tr><td>Subtotal dos ingressos</td><td><%= Util.moeda(pedido.getSubtotalItens()) %></td></tr>
  <tr><td>Taxa de conveniência (10%)</td><td><%= Util.moeda(pedido.getTaxaConveniencia()) %></td></tr>
  <tr class="total"><td>Total</td><td><%= Util.moeda(pedido.getValorTotal()) %></td></tr>
  <% if (pedido.getPagamento() != null) { %>
    <tr><td>Pagamento</td><td><%= Util.esc(pedido.getPagamento().getModalidade().getDescricao()) %> · <%= Util.esc(pedido.getPagamento().getStatusTransacao()) %></td></tr>
  <% } %>
</table>

<% if (aprovado) { %>
  <h2>Ingressos</h2>
  <div class="grade">
  <% for (ItemPedido it : pedido.getItens()) {
       for (Ingresso ing : it.getIngressos()) { %>
    <article class="cartao ingresso">
      <div class="qr"><%= Qr.svg(ing.getQrCode(), 150) %></div>
      <h2><%= Util.esc(ing.getNomeParticipante()) %></h2>
      <div class="meta"><%= Util.esc(it.getLoteIngresso().getNome()) %></div>
      <code><%= Util.esc(ing.getQrCode()) %></code>
      <% if (ing.isImpresso()) { %>
        <span class="selo">🖨️ Impresso</span>
      <% } else { %>
        <form method="post" action="imprimir.jsp">
          <input type="hidden" name="pedido" value="<%= pedido.getId() %>">
          <input type="hidden" name="ingresso" value="<%= ing.getId() %>">
          <button type="submit" class="sec">Imprimir no totem</button>
        </form>
      <% } %>
    </article>
  <% } } %>
  </div>
<% } %>
<p><a class="botao sec" href="meus-pedidos.jsp">← Meus pedidos</a></p>
<%@ include file="_rodape.jspf" %>
