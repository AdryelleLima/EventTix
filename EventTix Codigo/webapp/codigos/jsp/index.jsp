<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, daos.EventoDao, objetos.Evento, web.Util" %>
<% request.setAttribute("titulo", "Eventos"); %>
<%@ include file="_topo.jspf" %>
<%
  List<Evento> eventos = null;
  String erroBanco = null;
  try {
    eventos = new EventoDao().listarTodos();
  } catch (RuntimeException e) {
    erroBanco = e.getMessage();
  }
%>
<h1>Próximos eventos</h1>
<p class="sub">Escolha um evento e garanta seu ingresso.</p>

<% if (erroBanco != null) { %>
  <div class="aviso erro">Não foi possível carregar os eventos: <%= Util.esc(erroBanco) %></div>
<% } else if (eventos.isEmpty()) { %>
  <div class="aviso">Nenhum evento cadastrado ainda.</div>
<% } else { %>
  <div class="grade">
  <% for (Evento ev : eventos) { %>
    <article class="cartao">
      <span class="selo <%= ev.getClassificacaoEtaria() >= 18 ? "adulto" : "" %>">
        <%= ev.getClassificacaoEtaria() == 0 ? "Livre" : ev.getClassificacaoEtaria() + "+" %>
      </span>
      <h2><%= Util.esc(ev.getTitulo()) %></h2>
      <div class="meta">📅 <%= Util.dataHora(ev.getDataHora()) %></div>
      <div class="meta">📍 <%= Util.esc(ev.getLocal()) %></div>
      <a class="botao" href="evento.jsp?id=<%= ev.getId() %>">Ver ingressos</a>
    </article>
  <% } %>
  </div>
<% } %>
<%@ include file="_rodape.jspf" %>
