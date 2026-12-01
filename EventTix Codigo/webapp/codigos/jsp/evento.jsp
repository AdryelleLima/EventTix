<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, web.CompraService, objetos.Cliente, objetos.Evento, objetos.LoteIngresso, web.Util" %>
<%
  Long id = Util.paraLong(request.getParameter("id"));
  Evento ev = id == null ? null : CompraService.carregarEvento(id);
  if (ev == null) {
    response.sendRedirect("index.jsp");
    return;
  }
  List<LoteIngresso> lotes = ev.getLotes();
  request.setAttribute("titulo", ev.getTitulo());
%>
<%@ include file="_topo.jspf" %>
<%
  boolean ehCliente = usuarioLogado instanceof Cliente;
  boolean idadeOk = ehCliente && ev.permitidaIdade(((Cliente) usuarioLogado).calcularIdade());
%>
<h1><%= Util.esc(ev.getTitulo()) %></h1>
<p class="sub">
  📅 <%= Util.dataHora(ev.getDataHora()) %> · 📍 <%= Util.esc(ev.getLocal()) %> ·
  Classificação: <%= ev.getClassificacaoEtaria() == 0 ? "livre" : ev.getClassificacaoEtaria() + " anos" %> ·
  Capacidade: <%= ev.getCapacidadeMaxima() %>
</p>

<h2>Ingressos</h2>
<% if (usuarioLogado == null) { %>
  <div class="aviso">Para comprar, <a href="login.jsp">entre</a> ou <a href="cadastro.jsp">cadastre-se</a>.</div>
<% } else if (!ehCliente) { %>
  <div class="aviso">Apenas clientes podem comprar ingressos.</div>
<% } else if (!idadeOk) { %>
  <div class="aviso erro">Compra bloqueada: este evento é para maiores de <%= ev.getClassificacaoEtaria() %> anos
    e você tem <%= ((Cliente) usuarioLogado).calcularIdade() %>.</div>
<% } %>

<% if (lotes.isEmpty()) { %>
  <div class="aviso">Este evento ainda não tem lotes à venda.</div>
<% } else { %>
  <form method="post" action="participantes.jsp">
    <input type="hidden" name="evento" value="<%= ev.getId() %>">
    <table>
      <tr><th>Lote</th><th>Preço</th><th>Disponíveis</th><% if (idadeOk) { %><th>Quantidade</th><% } %></tr>
      <% for (LoteIngresso l : lotes) { %>
        <tr>
          <td><%= Util.esc(l.getNome()) %></td>
          <td class="preco"><%= Util.moeda(l.getPrecoBase()) %></td>
          <td><%= l.getQuantidadeDisponivel() > 0 ? l.getQuantidadeDisponivel() : "Esgotado" %></td>
          <% if (idadeOk) { %>
            <td><input class="qtd" type="number" name="qtd_<%= l.getId() %>" min="0"
                       max="<%= l.getQuantidadeDisponivel() %>" value="0"
                       <%= l.getQuantidadeDisponivel() == 0 ? "disabled" : "" %>></td>
          <% } %>
        </tr>
      <% } %>
    </table>
    <p class="meta">Taxa de conveniência de 10% sobre o subtotal, discriminada no checkout.</p>
    <% if (idadeOk) { %><button type="submit">Continuar: dados dos participantes →</button><% } %>
  </form>
<% } %>
<p><a class="botao sec" href="index.jsp">← Voltar</a></p>
<%@ include file="_rodape.jspf" %>
