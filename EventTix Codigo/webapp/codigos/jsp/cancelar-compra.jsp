<%@ page contentType="text/html; charset=UTF-8" %>
<%
  // Cancelar antes de pagar: nada foi cobrado nem gravado, basta descartar o carrinho.
  Object eventoId = session.getAttribute("carrinhoEvento");
  session.removeAttribute("carrinho");
  session.removeAttribute("participantes");
  session.removeAttribute("carrinhoEvento");
  response.sendRedirect(eventoId != null ? "evento.jsp?id=" + eventoId : "index.jsp");
%>
