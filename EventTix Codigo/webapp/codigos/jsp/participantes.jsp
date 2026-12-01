<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*, web.CompraService, web.Participante, objetos.*, web.Util" %>
<%
  request.setCharacterEncoding("UTF-8");
  if (!(session.getAttribute("usuario") instanceof Cliente)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Cliente cliente = (Cliente) session.getAttribute("usuario");

  // 1) Chegada da tela do evento: guarda o carrinho e recarrega por GET
  if ("POST".equalsIgnoreCase(request.getMethod()) && request.getParameter("evento") != null) {
    Map<Long, Integer> novo = new HashMap<>();
    for (String nome : request.getParameterMap().keySet()) {
      if (nome.startsWith("qtd_")) {
        Long loteId = Util.paraLong(nome.substring(4));
        try {
          int q = Integer.parseInt(request.getParameter(nome).trim());
          if (loteId != null && q > 0) novo.put(loteId, q);
        } catch (NumberFormatException ignorar) { }
      }
    }
    session.setAttribute("carrinhoEvento", Util.paraLong(request.getParameter("evento")));
    session.setAttribute("carrinho", novo);
    session.removeAttribute("participantes"); // quantidade pode ter mudado
    response.sendRedirect("participantes.jsp");
    return;
  }

  Long eventoId = (Long) session.getAttribute("carrinhoEvento");
  @SuppressWarnings("unchecked")
  Map<Long, Integer> carrinho = (Map<Long, Integer>) session.getAttribute("carrinho");
  if (eventoId == null || carrinho == null) {
    response.sendRedirect("index.jsp");
    return;
  }

  // Monta o pedido sem participantes so para validar idade do comprador e estoque (passos 1 e 2)
  String erro = null;
  PedidoCompra pedido = null;
  try {
    pedido = CompraService.montar(cliente, eventoId, carrinho);
  } catch (RuntimeException e) {
    erro = e.getMessage();
  }

  // Total de ingressos e o lote de cada um (mesma ordem usada para distribuir os participantes)
  List<String> lotesDosIngressos = new ArrayList<>();
  if (pedido != null) {
    for (ItemPedido it : pedido.getItens()) {
      for (int k = 0; k < it.getQuantidade(); k++) lotesDosIngressos.add(it.getLoteIngresso().getNome());
    }
  }
  int total = lotesDosIngressos.size();

  // Valores a mostrar nos campos: digitados agora, ou os ja salvos na sessao
  String[] nomes = new String[total], cpfs = new String[total], nascs = new String[total];
  @SuppressWarnings("unchecked")
  List<Participante> salvos = (List<Participante>) session.getAttribute("participantes");
  for (int i = 0; i < total; i++) {
    nomes[i] = salvos != null && i < salvos.size() ? salvos.get(i).nome : "";
    cpfs[i] = salvos != null && i < salvos.size() ? salvos.get(i).cpf : "";
    nascs[i] = salvos != null && i < salvos.size() ? salvos.get(i).nascimento : "";
  }

  // 2) Envio do formulario de participantes
  if (pedido != null && "POST".equalsIgnoreCase(request.getMethod())) {
    List<Participante> lista = new ArrayList<>();
    for (int i = 0; i < total; i++) {
      nomes[i] = Util.texto(request.getParameter("p_nome_" + i));
      cpfs[i] = Util.formatarCpf(request.getParameter("p_cpf_" + i));
      nascs[i] = Util.texto(request.getParameter("p_nasc_" + i));
      lista.add(new Participante(nomes[i], cpfs[i], nascs[i]));
    }
    try {
      for (int i = 0; i < total; i++) {
        if (Util.paraData(nascs[i]) == null) {
          throw new IllegalArgumentException("Ingresso " + (i + 1) + ": data de nascimento inválida. Use dd/mm/aaaa.");
        }
      }
      CompraService.montar(cliente, eventoId, carrinho, lista); // valida CPF e idade de cada um
      session.setAttribute("participantes", lista);
      response.sendRedirect("checkout.jsp");
      return;
    } catch (RuntimeException e) {
      erro = e.getMessage();
    }
  }
  request.setAttribute("titulo", "Participantes");
%>
<%@ include file="_topo.jspf" %>
<h1>Quem vai usar os ingressos?</h1>
<p class="sub">Informe os dados de cada participante. A idade é conferida com a classificação do evento.</p>
<% if (erro != null) { %><div class="aviso erro"><%= Util.esc(erro) %></div><% } %>

<% if (pedido == null) { %>
  <p><a class="botao sec" href="evento.jsp?id=<%= eventoId %>">← Voltar ao evento</a></p>
<% } else { %>
  <form method="post" action="participantes.jsp">
    <% for (int i = 0; i < total; i++) { %>
      <div class="painel bloco">
        <h3>Ingresso <%= i + 1 %> de <%= total %> · <%= Util.esc(lotesDosIngressos.get(i)) %></h3>
        <label for="p_nome_<%= i %>">Nome completo</label>
        <input id="p_nome_<%= i %>" name="p_nome_<%= i %>" required value="<%= Util.esc(nomes[i]) %>">
        <div class="duas-colunas">
          <div>
            <label for="p_cpf_<%= i %>">CPF</label>
            <input id="p_cpf_<%= i %>" name="p_cpf_<%= i %>" required data-mascara="cpf" inputmode="numeric"
                   maxlength="14" placeholder="000.000.000-00" value="<%= Util.esc(cpfs[i]) %>">
          </div>
          <div>
            <label for="p_nasc_<%= i %>">Data de nascimento</label>
            <input id="p_nasc_<%= i %>" name="p_nasc_<%= i %>" required data-mascara="data" inputmode="numeric"
                   maxlength="10" placeholder="dd/mm/aaaa" value="<%= Util.esc(nascs[i]) %>">
          </div>
        </div>
      </div>
    <% } %>
    <p>
      <button type="button" class="sec" id="usar-meus-dados"
              data-nome="<%= Util.esc(cliente.getNomeCompleto()) %>" data-cpf="<%= Util.esc(cliente.getCpf()) %>"
              data-nasc="<%= Util.data(cliente.getDataNascimento()) %>">Usar meus dados no 1º ingresso</button>
      <button type="submit">Continuar para o pagamento →</button>
    </p>
  </form>
  <p><a class="botao sec" href="cancelar-compra.jsp">Cancelar pedido</a></p>
<% } %>
<script src="<%= request.getContextPath() %>/codigos/js/mascaras.js"></script>
<%@ include file="_rodape.jspf" %>
