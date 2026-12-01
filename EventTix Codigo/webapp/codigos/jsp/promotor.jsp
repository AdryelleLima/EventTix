<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, daos.EventoDao, objetos.Evento, objetos.Promotor, web.Util" %>
<%
  if (!(session.getAttribute("usuario") instanceof Promotor)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Promotor promotor = (Promotor) session.getAttribute("usuario");
  List<Evento> eventos = new EventoDao().listarPorPromotor(promotor.getId());
  request.setAttribute("titulo", "Meus eventos");
%>
<%@ include file="_topo.jspf" %>
<h1>Meus eventos</h1>
<p class="sub"><%= Util.esc(promotor.getRazaoSocial()) %> · CNPJ <%= Util.esc(promotor.getCnpj()) %></p>
<p><a class="botao" href="evento-novo.jsp">+ Cadastrar evento</a> <a class="botao sec" href="vendas.jsp">Consultar vendas</a></p>
<% if (eventos.isEmpty()) { %>
  <div class="aviso">Você ainda não cadastrou nenhum evento.</div>
<% } else { %>
  <table>
    <tr><th>Evento</th><th>Data</th><th>Local</th><th>Capacidade</th><th>Classificação</th><th></th></tr>
    <% for (Evento ev : eventos) { %>
      <tr>
        <td><%= Util.esc(ev.getTitulo()) %></td>
        <td><%= Util.dataHora(ev.getDataHora()) %></td>
        <td><%= Util.esc(ev.getLocal()) %></td>
        <td><%= ev.getCapacidadeMaxima() %></td>
        <td><%= ev.getClassificacaoEtaria() == 0 ? "Livre" : ev.getClassificacaoEtaria() + "+" %></td>
        <td><a href="evento.jsp?id=<%= ev.getId() %>">Ver página</a></td>
      </tr>
    <% } %>
  </table>
<% } %>
<%@ include file="_rodape.jspf" %>
