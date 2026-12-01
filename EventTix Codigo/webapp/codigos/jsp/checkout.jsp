<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, web.CompraService, web.Participante, objetos.*, web.Util" %>
<%
  request.setCharacterEncoding("UTF-8");
  if (!(session.getAttribute("usuario") instanceof Cliente)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Cliente cliente = (Cliente) session.getAttribute("usuario");

  Long eventoId = (Long) session.getAttribute("carrinhoEvento");
  @SuppressWarnings("unchecked")
  Map<Long, Integer> carrinho = (Map<Long, Integer>) session.getAttribute("carrinho");
  @SuppressWarnings("unchecked")
  List<Participante> participantes = (List<Participante>) session.getAttribute("participantes");
  if (eventoId == null || carrinho == null) {
    response.sendRedirect("index.jsp");
    return;
  }
  if (participantes == null) { // fluxo do diagrama: participantes vem antes do pagamento
    response.sendRedirect("participantes.jsp");
    return;
  }

  String erro = (String) session.getAttribute("erroCompra");
  session.removeAttribute("erroCompra");
  String modalidadeTentada = (String) session.getAttribute("modalidadeTentada"); // mantem a escolha apos uma recusa
  session.removeAttribute("modalidadeTentada");
  PedidoCompra pedido = null;
  try {
    pedido = CompraService.montar(cliente, eventoId, carrinho, participantes);
  } catch (RuntimeException e) {
    erro = e.getMessage();
  }
  request.setAttribute("titulo", "Pagamento");
%>
<%@ include file="_topo.jspf" %>
<h1>Resumo da compra</h1>
<% if (erro != null) { %><div class="aviso erro"><%= Util.esc(erro) %></div><% } %>
<% if (pedido == null) { %>
  <p><a class="botao" href="participantes.jsp">Corrigir participantes</a>
     <a class="botao sec" href="evento.jsp?id=<%= eventoId %>">← Voltar ao evento</a></p>
<% } else { %>
  <p class="sub"><%= Util.esc(pedido.getEvento().getTitulo()) %> · <%= Util.dataHora(pedido.getEvento().getDataHora()) %></p>
  <table>
    <tr><th>Lote</th><th>Qtd</th><th>Preço unit.</th><th>Subtotal</th></tr>
    <% for (ItemPedido it : pedido.getItens()) { %>
      <tr>
        <td><%= Util.esc(it.getLoteIngresso().getNome()) %></td>
        <td><%= it.getQuantidade() %></td>
        <td><%= Util.moeda(it.getLoteIngresso().getPrecoBase()) %></td>
        <td><%= Util.moeda(it.getSubtotal()) %></td>
      </tr>
    <% } %>
  </table>
  <table class="totais">
    <tr><td>Subtotal dos ingressos</td><td><%= Util.moeda(pedido.getSubtotalItens()) %></td></tr>
    <tr><td>Taxa de conveniência (10%)</td><td><%= Util.moeda(pedido.getTaxaConveniencia()) %></td></tr>
    <tr class="total"><td>Total</td><td><%= Util.moeda(pedido.getValorTotal()) %></td></tr>
  </table>
  <h2>Participantes</h2>
  <table>
    <tr><th>Ingresso</th><th>Participante</th><th>CPF</th><th>Nascimento</th></tr>
    <% int n = 1; for (ItemPedido it : pedido.getItens()) { for (Ingresso ing : it.getIngressos()) { %>
      <tr>
        <td><%= n++ %> · <%= Util.esc(it.getLoteIngresso().getNome()) %></td>
        <td><%= Util.esc(ing.getNomeParticipante()) %></td>
        <td><%= Util.esc(ing.getCpfParticipante()) %></td>
        <td><%= Util.data(ing.getDataNascParticipante()) %></td>
      </tr>
    <% } } %>
  </table>
  <p><a href="participantes.jsp">Alterar participantes</a></p>

  <form class="painel" method="post" action="pagar.jsp">
    <label>Forma de pagamento</label>
    <% for (ModalidadePagamento m : ModalidadePagamento.values()) { %>
      <label class="opcao"><input type="radio" name="modalidade" value="<%= m.name() %>"
        <%= (modalidadeTentada != null ? m.name().equals(modalidadeTentada) : m == ModalidadePagamento.PIX) ? "checked" : "" %>>
        <%= Util.esc(m.getDescricao()) %></label>
    <% } %>

    <div id="dados-cartao">
      <label for="cartao_numero">Número do cartão</label>
      <input id="cartao_numero" name="cartao_numero" data-mascara="cartao" inputmode="numeric" maxlength="19"
             placeholder="0000 0000 0000 0000" autocomplete="off">
      <label for="cartao_titular">Nome impresso no cartão</label>
      <input id="cartao_titular" name="cartao_titular" autocomplete="off">
      <div class="duas-colunas">
        <div>
          <label for="cartao_validade">Validade</label>
          <input id="cartao_validade" name="cartao_validade" data-mascara="validade" inputmode="numeric"
                 maxlength="5" placeholder="MM/AA" autocomplete="off">
        </div>
        <div>
          <label for="cartao_cvv">CVV</label>
          <input id="cartao_cvv" name="cartao_cvv" data-mascara="cvv" inputmode="numeric" maxlength="3"
                 placeholder="000" autocomplete="off">
        </div>
      </div>
      <p class="meta">Simulação: use o cartão de teste <code>4111 1111 1111 1111</code>. Números inválidos são recusados.</p>
    </div>
    <p class="meta" id="info-pix">Pix: a aprovação é imediata (simulada).</p>
    <button type="submit">Pagar <%= Util.moeda(pedido.getValorTotal()) %></button>
  </form>
  <p><a class="botao sec" href="cancelar-compra.jsp">Cancelar pedido</a></p>
<% } %>
<script src="<%= request.getContextPath() %>/codigos/js/mascaras.js"></script>
<script>
  // Mostra os campos do cartao so no credito; no Pix, uma observacao.
  var modalidades = document.querySelectorAll('input[name="modalidade"]');
  function atualizarPagamento() {
    var marcada = document.querySelector('input[name="modalidade"]:checked');
    var credito = marcada && marcada.value === 'CREDITO';
    var bloco = document.getElementById('dados-cartao');
    if (!bloco) return;
    bloco.style.display = credito ? 'block' : 'none';
    document.getElementById('info-pix').style.display = credito ? 'none' : 'block';
    ['cartao_numero', 'cartao_titular', 'cartao_validade', 'cartao_cvv'].forEach(function (id) {
      document.getElementById(id).required = credito;
    });
  }
  modalidades.forEach(function (r) { r.addEventListener('change', atualizarPagamento); });
  atualizarPagamento();
</script>
<%@ include file="_rodape.jspf" %>
