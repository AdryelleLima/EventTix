<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, web.CompraService, web.Participante, objetos.*, web.Util" %>
<%
  request.setCharacterEncoding("UTF-8");
  if (!"POST".equalsIgnoreCase(request.getMethod()) || !(session.getAttribute("usuario") instanceof Cliente)) {
    response.sendRedirect("index.jsp");
    return;
  }
  Cliente cliente = (Cliente) session.getAttribute("usuario");
  Long eventoId = (Long) session.getAttribute("carrinhoEvento");
  @SuppressWarnings("unchecked")
  Map<Long, Integer> carrinho = (Map<Long, Integer>) session.getAttribute("carrinho");
  @SuppressWarnings("unchecked")
  List<Participante> participantes = (List<Participante>) session.getAttribute("participantes");
  if (eventoId == null || carrinho == null || participantes == null) {
    response.sendRedirect("index.jsp");
    return;
  }
  try {
    ModalidadePagamento modalidade = ModalidadePagamento.fromTexto(request.getParameter("modalidade"));
    // Os dados do cartao so existem nesta requisicao: sao validados e descartados (nunca gravados).
    DadosCartao cartao = modalidade == ModalidadePagamento.CREDITO
        ? new DadosCartao(request.getParameter("cartao_numero"), request.getParameter("cartao_titular"),
                          request.getParameter("cartao_validade"), request.getParameter("cartao_cvv"))
        : null;
    PedidoCompra pedido = CompraService.finalizar(cliente, eventoId, carrinho, participantes, modalidade, cartao);
    if (pedido.getStatus() == StatusPedido.APROVADO) {
      session.removeAttribute("carrinho");
      session.removeAttribute("carrinhoEvento");
      session.removeAttribute("participantes");
      response.sendRedirect("pedido.jsp?id=" + pedido.getId());
    } else {
      // Fragmento «alt» [pagamento recusado]: informa a recusa e deixa tentar de novo (o carrinho continua na sessao)
      String motivo = pedido.getPagamento() != null ? pedido.getPagamento().getMotivoRecusa() : null;
      session.setAttribute("erroCompra", "Pagamento recusado" + (motivo != null ? ": " + motivo : "")
          + ". Nada foi cobrado e o estoque não foi alterado. Confira os dados e tente novamente.");
      session.setAttribute("modalidadeTentada", modalidade.name());
      response.sendRedirect("checkout.jsp");
    }
  } catch (RuntimeException e) {
    session.setAttribute("erroCompra", e.getMessage());
    response.sendRedirect("checkout.jsp");
  }
%>
