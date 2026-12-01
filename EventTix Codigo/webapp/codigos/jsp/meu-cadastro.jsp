<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="daos.PromotorDao, objetos.Promotor, web.Util" %>
<%
  request.setCharacterEncoding("UTF-8");
  if (!(session.getAttribute("usuario") instanceof Promotor)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Promotor promotor = (Promotor) session.getAttribute("usuario");
  String erro = null, ok = null;

  // Valores mostrados no formulario: os do cadastro, ou o que a pessoa digitou se houve erro
  boolean enviou = "POST".equalsIgnoreCase(request.getMethod());
  String razao = enviou ? Util.texto(request.getParameter("razao")) : promotor.getRazaoSocial();
  String cnpj = enviou ? Util.texto(request.getParameter("cnpj")) : promotor.getCnpj();
  String email = enviou ? Util.texto(request.getParameter("email")) : promotor.getEmail();

  if (enviou) {
    // Manter cadastro: qualquer alteracao exige confirmar a senha atual
    String senhaAtual = request.getParameter("senha_atual");
    String novaSenha = Util.texto(request.getParameter("nova_senha"));
    String emailAntigo = promotor.getEmail(), razaoAntiga = promotor.getRazaoSocial(),
           cnpjAntigo = promotor.getCnpj(), senhaAntiga = promotor.getSenha();
    try {
      if (senhaAtual == null || !senhaAtual.equals(promotor.getSenha())) {
        throw new IllegalArgumentException("Senha atual incorreta.");
      }
      if (email.isEmpty()) throw new IllegalArgumentException("E-mail é obrigatório.");
      if (!Util.cnpjTemQuatorzeDigitos(cnpj)) throw new IllegalArgumentException("CNPJ inválido: precisa ter 14 dígitos.");
      if (!novaSenha.isEmpty() && novaSenha.length() < 4) {
        throw new IllegalArgumentException("A nova senha deve ter pelo menos 4 caracteres.");
      }
      promotor.setRazaoSocial(razao);
      promotor.setCnpj(Util.formatarCnpj(cnpj));
      promotor.setEmail(email);
      if (!novaSenha.isEmpty()) promotor.setSenha(novaSenha);
      new PromotorDao().atualizar(promotor);
      ok = "Cadastro atualizado com sucesso.";
      cnpj = promotor.getCnpj();
    } catch (RuntimeException e) {
      // Falhou: volta o objeto da sessao ao que estava gravado
      promotor.setEmail(emailAntigo); promotor.setSenha(senhaAntiga);
      try { promotor.setRazaoSocial(razaoAntiga); promotor.setCnpj(cnpjAntigo); } catch (RuntimeException ignorar) { }
      String m = String.valueOf(e.getMessage());
      erro = m.contains("Duplicate") ? "Já existe outra conta com esse e-mail ou CNPJ." : m;
    }
  }
  request.setAttribute("titulo", "Meu cadastro");
%>
<%@ include file="_topo.jspf" %>
<div class="centralizado">
<h1>Meu cadastro</h1>
<p class="sub">Atualize os dados do promotor.</p>
<% if (erro != null) { %><div class="aviso erro"><%= Util.esc(erro) %></div><% } %>
<% if (ok != null) { %><div class="aviso ok"><%= Util.esc(ok) %></div><% } %>
<form class="painel" method="post" action="meu-cadastro.jsp">
  <label for="razao">Razão social</label>
  <input id="razao" name="razao" required value="<%= Util.esc(razao) %>">
  <label for="cnpj">CNPJ</label>
  <input id="cnpj" name="cnpj" required data-mascara="cnpj" inputmode="numeric" maxlength="18" value="<%= Util.esc(cnpj) %>">
  <label for="email">E-mail</label>
  <input id="email" name="email" type="email" required value="<%= Util.esc(email) %>">
  <label for="nova_senha">Nova senha <span class="meta">(deixe em branco para manter)</span></label>
  <input id="nova_senha" name="nova_senha" type="password" minlength="4" autocomplete="new-password">
  <label for="senha_atual">Senha atual <span class="meta">(obrigatória para salvar)</span></label>
  <input id="senha_atual" name="senha_atual" type="password" required autocomplete="current-password">
  <button type="submit">Salvar alterações</button>
</form>
<p><a class="botao sec" href="promotor.jsp">← Meus eventos</a></p>
</div>
<script src="<%= request.getContextPath() %>/codigos/js/mascaras.js"></script>
<%@ include file="_rodape.jspf" %>
