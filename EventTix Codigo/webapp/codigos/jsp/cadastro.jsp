<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalDate, daos.ClienteDao, daos.PromotorDao, objetos.Cliente, objetos.Promotor, objetos.Usuario, web.Util" %>
<%
  request.setCharacterEncoding("UTF-8");
  String tipo = "promotor".equals(request.getParameter("tipo")) ? "promotor" : "cliente";
  String erro = null;
  if ("POST".equalsIgnoreCase(request.getMethod())) {
    try {
      String email = Util.texto(request.getParameter("email"));
      String senha = Util.texto(request.getParameter("senha"));
      if (email.isEmpty() || senha.length() < 4) {
        throw new IllegalArgumentException("Informe um e-mail e uma senha com pelo menos 4 caracteres.");
      }
      Usuario novo;
      if (tipo.equals("promotor")) {
        String cnpj = Util.texto(request.getParameter("cnpj"));
        if (!Util.cnpjTemQuatorzeDigitos(cnpj)) {
          throw new IllegalArgumentException("CNPJ inválido: precisa ter 14 dígitos.");
        }
        Promotor promotor = new Promotor(null, email, senha,
            Util.texto(request.getParameter("razao")), Util.formatarCnpj(cnpj));
        new PromotorDao().inserir(promotor);
        novo = promotor;
      } else {
        String cpf = Util.texto(request.getParameter("cpf"));
        if (!Util.cpfTemOnzeDigitos(cpf)) {
          throw new IllegalArgumentException("CPF inválido: precisa ter 11 dígitos.");
        }
        LocalDate nasc = Util.paraData(request.getParameter("nascimento"));
        if (nasc == null) {
          throw new IllegalArgumentException("Data de nascimento inválida. Use o formato dd/mm/aaaa.");
        }
        Cliente cliente = new Cliente(null, email, senha,
            Util.texto(request.getParameter("nome")), Util.formatarCpf(cpf),
            Util.texto(request.getParameter("telefone")), nasc);
        new ClienteDao().inserir(cliente);
        novo = cliente;
      }
      session.setAttribute("usuario", novo);
      response.sendRedirect(tipo.equals("promotor") ? "promotor.jsp" : "index.jsp");
      return;
    } catch (IllegalArgumentException e) {
      erro = e.getMessage();
    } catch (RuntimeException e) {
      String m = String.valueOf(e.getMessage());
      erro = m.contains("Duplicate") ? "Já existe uma conta com esse e-mail, CPF ou CNPJ." : "Erro ao cadastrar: " + m;
    }
  }
  request.setAttribute("titulo", "Cadastrar-se");
%>
<%@ include file="_topo.jspf" %>
<div class="centralizado">
<h1>Criar conta</h1>
<p class="sub">Escolha o tipo de conta.</p>
<% if (erro != null) { %><div class="aviso erro"><%= Util.esc(erro) %></div><% } %>
<form class="painel" method="post" action="cadastro.jsp" id="form-cadastro">
  <div class="abas">
    <label class="aba"><input type="radio" name="tipo" value="cliente" <%= tipo.equals("cliente") ? "checked" : "" %>> Sou cliente</label>
    <label class="aba"><input type="radio" name="tipo" value="promotor" <%= tipo.equals("promotor") ? "checked" : "" %>> Sou promotor</label>
  </div>

  <div id="grupo-cliente">
    <label for="nome">Nome completo</label>
    <input id="nome" name="nome" value="<%= Util.esc(request.getParameter("nome")) %>">
    <label for="cpf">CPF</label>
    <input id="cpf" name="cpf" data-mascara="cpf" inputmode="numeric" maxlength="14" placeholder="000.000.000-00" value="<%= Util.esc(request.getParameter("cpf")) %>">
    <label for="telefone">Telefone</label>
    <input id="telefone" name="telefone" placeholder="(47) 99999-0000" value="<%= Util.esc(request.getParameter("telefone")) %>">
    <label for="nascimento">Data de nascimento</label>
    <input id="nascimento" name="nascimento" data-mascara="data" type="text" inputmode="numeric" maxlength="10" placeholder="dd/mm/aaaa" value="<%= Util.esc(request.getParameter("nascimento")) %>">
  </div>

  <div id="grupo-promotor">
    <label for="razao">Razão social</label>
    <input id="razao" name="razao" value="<%= Util.esc(request.getParameter("razao")) %>">
    <label for="cnpj">CNPJ</label>
    <input id="cnpj" name="cnpj" data-mascara="cnpj" inputmode="numeric" maxlength="18" placeholder="00.000.000/0000-00" value="<%= Util.esc(request.getParameter("cnpj")) %>">
  </div>

  <label for="email">E-mail</label>
  <input id="email" name="email" type="email" required value="<%= Util.esc(request.getParameter("email")) %>">
  <label for="senha">Senha</label>
  <input id="senha" name="senha" type="password" required minlength="4">
  <button type="submit">Cadastrar</button>
</form>
<p class="meta">Já tem conta? <a href="login.jsp">Entrar</a></p>
</div>
<script src="<%= request.getContextPath() %>/codigos/js/mascaras.js"></script>
<script>
  // Mostra so os campos do tipo escolhido e marca como obrigatorios apenas esses.
  var radios = document.querySelectorAll('input[name="tipo"]');
  function atualizar() {
    var promotor = document.querySelector('input[name="tipo"]:checked').value === 'promotor';
    document.getElementById('grupo-cliente').style.display = promotor ? 'none' : 'block';
    document.getElementById('grupo-promotor').style.display = promotor ? 'block' : 'none';
    ['nome', 'cpf', 'nascimento'].forEach(function (id) { document.getElementById(id).required = !promotor; });
    ['razao', 'cnpj'].forEach(function (id) { document.getElementById(id).required = promotor; });
  }
  radios.forEach(function (r) { r.addEventListener('change', atualizar); });
  atualizar();
</script>
<%@ include file="_rodape.jspf" %>
