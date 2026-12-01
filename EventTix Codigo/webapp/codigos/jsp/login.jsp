<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="objetos.Usuario, web.Autenticacao, web.Util" %>
<%
  request.setCharacterEncoding("UTF-8");
  String erro = null;
  if ("POST".equalsIgnoreCase(request.getMethod())) {
    try {
      Usuario u = Autenticacao.autenticar(request.getParameter("email"), request.getParameter("senha"));
      if (u == null) {
        erro = "E-mail ou senha inválidos.";
      } else {
        session.setAttribute("usuario", u);
        // Cada perfil cai na sua area
        response.sendRedirect(u instanceof objetos.Promotor ? "promotor.jsp"
            : u instanceof objetos.Administrador ? "relatorio.jsp" : "index.jsp");
        return;
      }
    } catch (RuntimeException e) {
      erro = "Erro ao entrar: " + e.getMessage();
    }
  }
  request.setAttribute("titulo", "Entrar");
%>
<%@ include file="_topo.jspf" %>
<div class="centralizado">
<h1>Entrar</h1>
<p class="sub">Acesse sua conta de cliente, promotor ou administrador.</p>
<% if (erro != null) { %><div class="aviso erro"><%= Util.esc(erro) %></div><% } %>
<form class="painel" method="post" action="login.jsp">
  <label for="email">E-mail</label>
  <input id="email" name="email" type="email" required value="<%= Util.esc(request.getParameter("email")) %>">
  <label for="senha">Senha</label>
  <input id="senha" name="senha" type="password" required>
  <button type="submit">Entrar</button>
</form>
<p class="meta">Ainda não tem conta? <a href="cadastro.jsp">Cadastre-se</a></p>
</div>
<%@ include file="_rodape.jspf" %>
