// Mascaras de digitacao: data (dd/mm/aaaa) e CPF (000.000.000-00).
function aplicarMascara(campo, formatar) {
  campo.addEventListener('input', function () { campo.value = formatar(campo.value.replace(/\D/g, '')); });
  campo.value = formatar(campo.value.replace(/\D/g, ''));
}
function formatarData(n) {
  n = n.slice(0, 8);
  if (n.length > 4) return n.slice(0, 2) + '/' + n.slice(2, 4) + '/' + n.slice(4);
  if (n.length > 2) return n.slice(0, 2) + '/' + n.slice(2);
  return n;
}
function formatarCpf(n) {
  n = n.slice(0, 11);
  if (n.length > 9) return n.slice(0, 3) + '.' + n.slice(3, 6) + '.' + n.slice(6, 9) + '-' + n.slice(9);
  if (n.length > 6) return n.slice(0, 3) + '.' + n.slice(3, 6) + '.' + n.slice(6);
  if (n.length > 3) return n.slice(0, 3) + '.' + n.slice(3);
  return n;
}
function formatarCnpj(n) {
  n = n.slice(0, 14);
  if (n.length > 12) return n.slice(0, 2) + '.' + n.slice(2, 5) + '.' + n.slice(5, 8) + '/' + n.slice(8, 12) + '-' + n.slice(12);
  if (n.length > 8) return n.slice(0, 2) + '.' + n.slice(2, 5) + '.' + n.slice(5, 8) + '/' + n.slice(8);
  if (n.length > 5) return n.slice(0, 2) + '.' + n.slice(2, 5) + '.' + n.slice(5);
  if (n.length > 2) return n.slice(0, 2) + '.' + n.slice(2);
  return n;
}
function formatarHora(n) {
  n = n.slice(0, 4);
  return n.length > 2 ? n.slice(0, 2) + ':' + n.slice(2) : n;
}
document.querySelectorAll('[data-mascara="hora"]').forEach(function (c) { aplicarMascara(c, formatarHora); });
function formatarCartao(n) {
  return n.slice(0, 16).replace(/(\d{4})(?=\d)/g, '$1 ');
}
function formatarValidade(n) {
  n = n.slice(0, 4);
  return n.length > 2 ? n.slice(0, 2) + '/' + n.slice(2) : n;
}
document.querySelectorAll('[data-mascara="cartao"]').forEach(function (c) { aplicarMascara(c, formatarCartao); });
document.querySelectorAll('[data-mascara="validade"]').forEach(function (c) { aplicarMascara(c, formatarValidade); });
document.querySelectorAll('[data-mascara="cvv"]').forEach(function (c) { aplicarMascara(c, function (n) { return n.slice(0, 3); }); });
document.querySelectorAll('[data-mascara="cnpj"]').forEach(function (c) { aplicarMascara(c, formatarCnpj); });
document.querySelectorAll('[data-mascara="data"]').forEach(function (c) { aplicarMascara(c, formatarData); });
document.querySelectorAll('[data-mascara="cpf"]').forEach(function (c) { aplicarMascara(c, formatarCpf); });

// Botao "Usar meus dados": preenche o primeiro participante com os dados do comprador.
var usarMeus = document.getElementById('usar-meus-dados');
if (usarMeus) {
  usarMeus.addEventListener('click', function () {
    document.getElementById('p_nome_0').value = usarMeus.dataset.nome;
    var cpf = document.getElementById('p_cpf_0'); cpf.value = formatarCpf(usarMeus.dataset.cpf.replace(/\D/g, ''));
    var nasc = document.getElementById('p_nasc_0'); nasc.value = usarMeus.dataset.nasc;
  });
}
