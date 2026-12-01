<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.math.BigDecimal, java.time.LocalDate, java.time.LocalDateTime, java.time.LocalTime, java.util.*, daos.EventoDao, daos.LoteIngressoDao, objetos.Evento, objetos.LoteIngresso, objetos.Promotor, web.Util" %>
<%
  request.setCharacterEncoding("UTF-8");
  if (!(session.getAttribute("usuario") instanceof Promotor)) {
    response.sendRedirect("login.jsp");
    return;
  }
  Promotor promotor = (Promotor) session.getAttribute("usuario");
  String erro = null;

  // Lotes digitados (para repreencher o formulario em caso de erro)
  List<String[]> lotesForm = new ArrayList<>();
  for (int i = 0; i < 50; i++) {
    if (request.getParameter("lote_nome_" + i) == null) break;
    lotesForm.add(new String[] {Util.texto(request.getParameter("lote_nome_" + i)),
        Util.texto(request.getParameter("lote_preco_" + i)), Util.texto(request.getParameter("lote_qtd_" + i))});
  }

  if ("POST".equalsIgnoreCase(request.getMethod())) {
    try {
      String titulo = Util.texto(request.getParameter("titulo"));
      String local = Util.texto(request.getParameter("local"));
      LocalDate data = Util.paraData(request.getParameter("data"));
      int capacidade, classificacao;
      try {
        capacidade = Integer.parseInt(Util.texto(request.getParameter("capacidade")));
        classificacao = Integer.parseInt(Util.texto(request.getParameter("classificacao")));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Capacidade e classificação devem ser números.");
      }
      if (titulo.isEmpty() || local.isEmpty()) throw new IllegalArgumentException("Título e local são obrigatórios.");
      if (data == null) throw new IllegalArgumentException("Data inválida. Use o formato dd/mm/aaaa.");
      LocalTime hora = Util.paraHora(request.getParameter("hora"));
      if (hora == null) throw new IllegalArgumentException("Horário inválido. Use o formato hh:mm (ex.: 21:00).");
      LocalDateTime dataHora = LocalDateTime.of(data, hora);
      if (dataHora.isBefore(LocalDateTime.now())) throw new IllegalArgumentException("A data e o horário do evento não podem estar no passado.");
      if (capacidade <= 0) throw new IllegalArgumentException("A capacidade máxima deve ser maior que zero.");

      // Configurar lotes de ingressos («include» do diagrama): ao menos um lote valido
      List<LoteIngresso> lotes = new ArrayList<>();
      int somaQtd = 0;
      for (String[] f : lotesForm) {
        if (f[0].isEmpty() && f[1].isEmpty() && f[2].isEmpty()) continue; // linha em branco
        BigDecimal preco;
        int qtd;
        try {
          preco = new BigDecimal(f[1].replace(',', '.'));
          qtd = Integer.parseInt(f[2]);
        } catch (NumberFormatException e) {
          throw new IllegalArgumentException("Lote \"" + f[0] + "\": preço ou quantidade inválidos.");
        }
        if (f[0].isEmpty()) throw new IllegalArgumentException("Todo lote precisa de um nome.");
        if (preco.signum() <= 0) throw new IllegalArgumentException("Lote \"" + f[0] + "\": o preço deve ser maior que zero.");
        if (qtd <= 0) throw new IllegalArgumentException("Lote \"" + f[0] + "\": a quantidade deve ser maior que zero.");
        somaQtd += qtd;
        lotes.add(new LoteIngresso(null, f[0], preco.setScale(2, java.math.RoundingMode.HALF_UP), qtd));
      }
      if (lotes.isEmpty()) throw new IllegalArgumentException("Configure pelo menos um lote de ingressos.");
      if (somaQtd > capacidade) {
        throw new IllegalArgumentException("A soma dos lotes (" + somaQtd + ") ultrapassa a capacidade máxima (" + capacidade + ").");
      }

      Evento evento = new Evento(null, titulo, dataHora, local, capacidade, classificacao);
      promotor.cadastrarEvento(evento);            // associacao "cadastra" do diagrama
      new EventoDao().inserir(evento);
      LoteIngressoDao loteDao = new LoteIngressoDao();
      for (LoteIngresso l : lotes) {
        loteDao.inserir(l, evento.getId());
        evento.adicionarLote(l);
      }
      response.sendRedirect("evento.jsp?id=" + evento.getId());
      return;
    } catch (IllegalArgumentException e) {
      erro = e.getMessage();
    } catch (RuntimeException e) {
      erro = "Erro ao cadastrar evento: " + e.getMessage();
    }
  }
  if (lotesForm.isEmpty()) lotesForm.add(new String[] {"", "", ""});
  request.setAttribute("titulo", "Cadastrar evento");
%>
<%@ include file="_topo.jspf" %>
<h1>Cadastrar evento</h1>
<p class="sub">Defina os dados do evento e configure os lotes de ingressos.</p>
<% if (erro != null) { %><div class="aviso erro"><%= Util.esc(erro) %></div><% } %>
<form method="post" action="evento-novo.jsp">
  <div class="painel bloco">
    <label for="titulo">Título</label>
    <input id="titulo" name="titulo" required value="<%= Util.esc(request.getParameter("titulo")) %>">
    <label for="local">Local</label>
    <input id="local" name="local" required value="<%= Util.esc(request.getParameter("local")) %>">
    <div class="duas-colunas">
      <div>
        <label for="data">Data</label>
        <input id="data" name="data" required data-mascara="data" inputmode="numeric" maxlength="10" placeholder="dd/mm/aaaa" value="<%= Util.esc(request.getParameter("data")) %>">
      </div>
      <div>
        <label for="hora">Horário</label>
        <input id="hora" name="hora" required data-mascara="hora" inputmode="numeric" maxlength="5" placeholder="hh:mm" value="<%= Util.esc(request.getParameter("hora")) %>">
      </div>
    </div>
    <label for="capacidade">Capacidade máxima</label>
    <input id="capacidade" name="capacidade" type="number" min="1" required value="<%= Util.esc(request.getParameter("capacidade")) %>">
    <label for="classificacao">Classificação indicativa</label>
    <select id="classificacao" name="classificacao">
      <% String cl = request.getParameter("classificacao");
         for (int c : new int[] {0, 10, 12, 14, 16, 18}) { %>
        <option value="<%= c %>" <%= String.valueOf(c).equals(cl) ? "selected" : "" %>><%= c == 0 ? "Livre" : c + " anos" %></option>
      <% } %>
    </select>
  </div>

  <h2>Lotes de ingressos</h2>
  <div class="painel bloco" id="lotes">
    <% for (int i = 0; i < lotesForm.size(); i++) { String[] f = lotesForm.get(i); %>
      <div class="lote-linha">
        <div><label>Nome do lote</label><input name="lote_nome_<%= i %>" placeholder="1º Lote, VIP..." value="<%= Util.esc(f[0]) %>"></div>
        <div><label>Preço (R$)</label><input name="lote_preco_<%= i %>" inputmode="decimal" placeholder="0,00" value="<%= Util.esc(f[1]) %>"></div>
        <div><label>Quantidade</label><input name="lote_qtd_<%= i %>" type="number" min="1" value="<%= Util.esc(f[2]) %>"></div>
      </div>
    <% } %>
  </div>
  <p><button type="button" class="sec" id="mais-lote">+ Adicionar lote</button></p>
  <p><button type="submit">Cadastrar evento</button> <a class="botao sec" href="promotor.jsp">Cancelar</a></p>
</form>
<script src="<%= request.getContextPath() %>/codigos/js/mascaras.js"></script>
<script>
  // Adiciona uma nova linha de lote copiando a ultima (com os campos vazios e indices novos).
  document.getElementById('mais-lote').addEventListener('click', function () {
    var area = document.getElementById('lotes');
    var linhas = area.querySelectorAll('.lote-linha');
    var nova = linhas[linhas.length - 1].cloneNode(true);
    var i = linhas.length;
    nova.querySelectorAll('input').forEach(function (campo) {
      campo.value = '';
      campo.name = campo.name.replace(/_\d+$/, '_' + i);
    });
    area.appendChild(nova);
  });
</script>
<%@ include file="_rodape.jspf" %>
