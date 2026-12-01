<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.math.BigDecimal, java.util.List, daos.RelatorioDao, daos.RelatorioDao.LinhaVenda, objetos.Promotor, web.Util" %>
<%
  if (!(session.getAttribute("usuario") instanceof Promotor)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Promotor promotor = (Promotor) session.getAttribute("usuario");
  List<LinhaVenda> linhas = new RelatorioDao().vendasDoPromotor(promotor.getId());
  int totalVendidos = 0;
  BigDecimal totalReceita = BigDecimal.ZERO;
  for (LinhaVenda l : linhas) { totalVendidos += l.vendidos; totalReceita = totalReceita.add(l.receita); }
  request.setAttribute("titulo", "Vendas");
%>
<%@ include file="_topo.jspf" %>
<h1>Consultar vendas</h1>
<p class="sub">Somente pedidos com pagamento aprovado. O valor é a arrecadação dos ingressos, sem a taxa de conveniência.</p>
<div class="resumo">
  <div class="cartao"><span class="meta">Ingressos vendidos</span><strong><%= totalVendidos %></strong></div>
  <div class="cartao"><span class="meta">Arrecadação total</span><strong class="preco"><%= Util.moeda(totalReceita) %></strong></div>
</div>
<% if (linhas.isEmpty()) { %>
  <div class="aviso">Nenhum evento cadastrado ainda. <a href="evento-novo.jsp">Cadastrar evento</a></div>
<% } %>
<%
  Long atual = null;
  for (int i = 0; i < linhas.size(); i++) {
    LinhaVenda l = linhas.get(i);
    if (!l.eventoId.equals(atual)) {
      if (atual != null) { %></table><% }
      atual = l.eventoId;
      int vendidosEvento = 0; BigDecimal receitaEvento = BigDecimal.ZERO;
      for (LinhaVenda x : linhas) if (x.eventoId.equals(atual)) { vendidosEvento += x.vendidos; receitaEvento = receitaEvento.add(x.receita); }
%>
  <h2><%= Util.esc(l.evento) %> <span class="meta">· <%= Util.dataHora(l.dataEvento) %> · <%= vendidosEvento %> de <%= l.capacidade %> vendidos · <%= Util.moeda(receitaEvento) %></span></h2>
  <table>
    <tr><th>Lote</th><th>Preço</th><th>Vendidos</th><th>Disponíveis</th><th>Arrecadação</th></tr>
<%  }
    if (l.loteId == null) { %>
    <tr><td colspan="5" class="meta">Este evento ainda não tem lotes.</td></tr>
<%  } else { %>
    <tr>
      <td><%= Util.esc(l.lote) %></td>
      <td><%= Util.moeda(l.precoBase) %></td>
      <td><%= l.vendidos %></td>
      <td><%= l.disponiveis %></td>
      <td class="preco"><%= Util.moeda(l.receita) %></td>
    </tr>
<%  }
  }
  if (atual != null) { %></table><% } %>
<%@ include file="_rodape.jspf" %>
