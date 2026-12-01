<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.math.BigDecimal, java.time.LocalDate, java.util.List, daos.RelatorioDao, daos.RelatorioDao.LinhaFinanceira, objetos.Administrador, objetos.Promotor, web.Util" %>
<%
  if (!(session.getAttribute("usuario") instanceof Administrador)) {
    response.sendRedirect("login.jsp");
    return;
  }
  RelatorioDao dao = new RelatorioDao();
  int anoAtual = LocalDate.now().getYear();
  int semAtual = LocalDate.now().getMonthValue() <= 6 ? 1 : 2;
  int ano = anoAtual, semestre = semAtual;
  Long promotorId = Util.paraLong(request.getParameter("promotor"));
  try { if (request.getParameter("ano") != null) ano = Integer.parseInt(request.getParameter("ano")); } catch (NumberFormatException e) { }
  try { if (request.getParameter("semestre") != null) semestre = Integer.parseInt(request.getParameter("semestre")); } catch (NumberFormatException e) { }
  if (semestre != 1 && semestre != 2) semestre = semAtual;
  LocalDate inicio = LocalDate.of(ano, semestre == 1 ? 1 : 7, 1);
  LocalDate fim = semestre == 1 ? LocalDate.of(ano, 6, 30) : LocalDate.of(ano, 12, 31);

  List<Promotor> promotores = dao.listarPromotores();
  List<LinhaFinanceira> linhas = dao.relatorioFinanceiro(inicio, fim, promotorId);
  request.setAttribute("titulo", "Relatório financeiro");
%>
<%@ include file="_topo.jspf" %>
<h1>Relatório financeiro</h1>
<p class="sub">Arrecadação por promotor no semestre (pedidos aprovados).</p>
<form class="filtros" method="get" action="relatorio.jsp">
  <div><label for="ano">Ano</label>
    <select id="ano" name="ano"><% for (int a = anoAtual + 1; a >= anoAtual - 4; a--) { %>
      <option value="<%= a %>" <%= a == ano ? "selected" : "" %>><%= a %></option><% } %></select></div>
  <div><label for="semestre">Semestre</label>
    <select id="semestre" name="semestre">
      <option value="1" <%= semestre == 1 ? "selected" : "" %>>1º (jan–jun)</option>
      <option value="2" <%= semestre == 2 ? "selected" : "" %>>2º (jul–dez)</option></select></div>
  <div><label for="promotor">Promotor</label>
    <select id="promotor" name="promotor">
      <option value="">Todos</option>
      <% for (Promotor p : promotores) { %>
        <option value="<%= p.getId() %>" <%= p.getId().equals(promotorId) ? "selected" : "" %>><%= Util.esc(p.getRazaoSocial()) %></option>
      <% } %></select></div>
  <button type="submit">Gerar</button>
</form>
<p class="meta">Período: <%= Util.data(inicio) %> a <%= Util.data(fim) %></p>

<% if (linhas.isEmpty()) { %>
  <div class="aviso">Nenhuma venda aprovada nesse período.</div>
<% } else {
     BigDecimal gSub = BigDecimal.ZERO, gTaxa = BigDecimal.ZERO, gTotal = BigDecimal.ZERO;
     int gIng = 0;
     for (int i = 0; i < linhas.size(); ) {
       Long pid = linhas.get(i).promotorId;
       int j = i; BigDecimal sub = BigDecimal.ZERO, taxa = BigDecimal.ZERO, tot = BigDecimal.ZERO; int ped = 0, ing = 0;
       while (j < linhas.size() && linhas.get(j).promotorId.equals(pid)) {
         LinhaFinanceira f = linhas.get(j);
         sub = sub.add(f.subtotal); taxa = taxa.add(f.taxa); tot = tot.add(f.total); ped += f.pedidos; ing += f.ingressos; j++;
       }
       gSub = gSub.add(sub); gTaxa = gTaxa.add(taxa); gTotal = gTotal.add(tot); gIng += ing;
%>
  <h2><%= Util.esc(linhas.get(i).razaoSocial) %> <span class="meta">· CNPJ <%= Util.esc(linhas.get(i).cnpj) %></span></h2>
  <table>
    <tr><th>Evento</th><th>Pedidos</th><th>Ingressos</th><th>Arrecadação (repasse)</th><th>Taxa de conveniência</th><th>Total pago</th></tr>
    <% for (int k = i; k < j; k++) { LinhaFinanceira f = linhas.get(k); %>
      <tr><td><%= Util.esc(f.evento) %></td><td><%= f.pedidos %></td><td><%= f.ingressos %></td>
          <td><%= Util.moeda(f.subtotal) %></td><td><%= Util.moeda(f.taxa) %></td><td><%= Util.moeda(f.total) %></td></tr>
    <% } %>
    <tr class="total-linha"><td>Total do promotor</td><td><%= ped %></td><td><%= ing %></td>
        <td class="preco"><%= Util.moeda(sub) %></td><td><%= Util.moeda(taxa) %></td><td><%= Util.moeda(tot) %></td></tr>
  </table>
<%     i = j;
     } %>
  <div class="resumo">
    <div class="cartao"><span class="meta">Ingressos no período</span><strong><%= gIng %></strong></div>
    <div class="cartao"><span class="meta">Arrecadação dos promotores</span><strong class="preco"><%= Util.moeda(gSub) %></strong></div>
    <div class="cartao"><span class="meta">Taxas de conveniência</span><strong><%= Util.moeda(gTaxa) %></strong></div>
    <div class="cartao"><span class="meta">Total movimentado</span><strong><%= Util.moeda(gTotal) %></strong></div>
  </div>
<% } %>
<%@ include file="_rodape.jspf" %>
