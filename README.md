# 🎟️ EventTix — Sistema Integrado de Venda e Gestão de Ingressos

> **Projeto Interdisciplinar Integrador — Final do 2º Semestre**  
> **Curso:** Análise e Desenvolvimento de Sistemas (ADS) — Faculdade de Tecnologia SENAC Blumenau  
> **Ano:** 2026  
> **Avaliação:** Projeto prático e teórico decisivo para a composição da nota final das disciplinas do 2º semestre.

---

## 📌 1. Visão Geral e Proposta do Projeto

O **EventTix** é uma plataforma digital desenvolvida para intermediar e otimizar a comercialização de ingressos entre organizadores de eventos (promotores) e o público consumidor (clientes).

### 💡 Problema a Resolver
A comercialização descentralizada ou informal de ingressos enfrenta falhas graves de controle operacional, financeiro e legal:
- **Overbooking e Falha de Concorrência:** Compras simultâneas que excedem a capacidade máxima do evento ou do lote por falta de controle transacional atômico.
- **Riscos Legais e Segurança Etária:** Descumprimento das normas da classificação indicativa previstas no Estatuto da Criança e do Adolescente (ECA - Arts. 75 e 258), expondo promotores a multas e sanções.
- **Falta de Transparência Financeira:** Exigências jurisprudenciais (STJ) quanto à discriminação transparente da taxa de conveniência de 10% e conciliação de receitas por promotor.

### 🎯 Solução Proposta
O EventTix automatiza o ciclo completo de vendas com regras de negócio rígidas:
1. **Verificação Automática de Censura Etária:** Validação da data de nascimento do cliente e dos participantes contra a classificação indicativa do evento no momento da compra.
2. **Prevenção Atômica de Overbooking:** Controle rigoroso de estoque por lotes e baixa transacional automatizada.
3. **Cálculo Transparente de Taxa de Conveniência:** Aplicação destacada da taxa de 10% sobre o subtotal dos itens da compra.
4. **Segurança no Acesso:** Emissão de bilhetes individuais vinculados ao participante com QR Code único, controle de utilização e suporte à impressão em totens presenciais.

---

## 👥 Autores do Projeto

- **Júlia L. Barbosa**
- **Hayanne Amaral**
- **Bruna B. Marcelino**
- **Matheus M. Samp**
- **Rafael Ribeiro**

---

## 🏗️ Modelagem e Engenharia de Software (UML)

O projeto foi estruturado com base nas boas práticas de **Programação Orientada a Objetos (POO)** e **Engenharia de Requisitos**, utilizando a Linguagem de Modelagem Unificada (**UML**).

### 📐 1. Diagrama de Casos de Uso
Mapeia as interações entre os atores do sistema:
- **Usuário (Abstrato):** Autenticação genérica (`email` e `senha`).
- **Cliente:** Cadastro, criação de pedidos, validação de censura, pagamento, recebimento de QR Code e impressão no totem.
- **Promotor:** Cadastro de eventos, configuração de lotes e consulta de vendas.
- **Administrador:** Emissão de relatórios financeiros consolidados por promotor e período.

### 📐 2. Diagrama de Classes
Define a estrutura orientada a objetos da aplicação:
- **Herança:** `Usuario` (abstrata) $\rightarrow$ `Cliente`, `Promotor` e `Administrador`.
- **Associações Diretas:** `Promotor` ($1$) cadastra `Evento` ($1..*$) | `Cliente` ($1$) realiza `PedidoCompra` ($1..*$).
- **Composições Fortes:** 
  - `Evento` ($1$) possui `LoteIngresso` ($1..*$)
  - `PedidoCompra` ($1$) contém `ItemPedido` ($1..*$) e compõe `Pagamento` ($0..1$)
  - `ItemPedido` ($1$) gera `Ingresso` ($1..*$)
  - `LoteIngresso` ($0..*$) vende/emite `Ingresso` ($0..*$)
- **Associações e Regras de Negócio:** 
  - `ItemPedido` ($1..*$) referencia `LoteIngresso` ($1$).
  - `Evento` ($1..*$) valida a classificação etária do `Ingresso`.
  - `PedidoCompra` contempla o cálculo explícito de `subtotalItens`, `taxaConveniencia` (10%) e `valorTotal`.
  - `Ingresso` armazena os dados individuais do portador (`nomeParticipante`, `cpfParticipante`, `dataNascParticipante`), além de `qrCode`, `impresso` e `utilizado`.
- **Enumeradores:** `StatusPedido` (`AGUARDANDO_PAGAMENTO`, `APROVADO`, `CANCELADO`) e `ModalidadePagamento` (`PIX`, `CREDITO`).

### 📐 3. Diagrama de Sequência
Modelagem temporal do fluxo principal de checkout de ingressos:
- Inclusão dos quadros de exceção `«break»` (idade < classificação etária e quantidade > disponível em estoque).
- Fragmento `«alt»` para aprovação ou recusa do pagamento.
- Fragmento `«opt»` para fluxo opcional de impressão de bilhete físico no totem.

---

## 🛠️ Tecnologias e Conceitos Aplicados

- **Linguagem de Modelagem:** UML (Astah / StarUML / Draw.io)
- **Conceitos de Engenharia de Software:** 
  * Programação Orientada a Objetos (POO - Herança, Encapsulamento, Polimorfismo, Abstração)
  * Levantamento e Análise de Requisitos de Negócio
  * Regras de Negócio e Tratamento Transacional de Estoque

---

## 🎓 Impacto Acadêmico

Este projeto integra o aprendizado interdisciplinar do **2º Semestre do curso de ADS da Faculdade SENAC Blumenau**, servindo como avaliação principal para a consolidação de competências em modelagem de software e orientação a objetos.


---

## 🧪 Testes — Bloco 1.1 (Enums do Diagrama de Classes)

**Autora dos testes:** Bruna B. Marcelino

### O que foi feito
O diagrama de classes tem duas caixas em cinza: `StatusPedido` e `ModalidadePagamento`. São listas fechadas de opções (como um menu com itens fixos). Criei programas de teste que conferem, automaticamente, se essas listas estão exatamente como o diagrama manda e se o sistema recusa qualquer opção que não existe.

Os testes ficam na pasta `EventTix Codigo/testes/`:

| Arquivo | O que confere |
|---|---|
| `TesteEnums.java` | As opções de cada lista, a ordem e o comportamento com valores errados |
| `TesteModalidadePagamentoDetalhado.java` | Os campos extras do `ModalidadePagamento` (texto da tela e código do banco) e as conversões. **Só funciona depois que o PR #13 for mesclado.** |

### O que foi validado ✅
- **StatusPedido:** tem exatamente 3 opções, nesta ordem: AGUARDANDO_PAGAMENTO, APROVADO, CANCELADO.
- **ModalidadePagamento:** tem exatamente 2 opções, nesta ordem: PIX e CREDITO.
- **Valores errados:** o sistema recusa opções que não existem (ex.: "PENDENTE", "BOLETO") e diferencia maiúsculas de minúsculas ("aprovado" é recusado, "APROVADO" é aceito).
- **Campos extras (versão do PR #13):**
  - PIX aparece como "Pix" na tela e é gravado como "pix" no banco;
  - CREDITO aparece como "Cartão de crédito" e é gravado como "cartao_credito";
  - o sistema converte do banco para a lista e do texto digitado para a lista, aceitando variações como "pix", "PIX", "  Pix  " e "cartão de crédito";
  - recusa texto vazio, só espaços, nulo e opções inexistentes;
  - ida e volta: converter para o código do banco e voltar sempre devolve a mesma opção.

### O que NÃO foi validado ⚠️
- Só foram testadas as duas listas (enums). As demais classes (Cliente, Evento, PedidoCompra, Ingresso etc.) **não** foram testadas neste bloco.
- Não foi testada a integração com banco de dados, telas (JSP) nem o fluxo real de compra.
- Os testes usam apenas Java puro. Não foi usado JUnit nem Maven, porque o repositório não os possui.
- `TesteModalidadePagamentoDetalhado.java` foi conferido contra uma cópia do código do PR #13, mas só valerá de fato depois que o PR #13 estiver na `main`.
- Foram feitas **duas verificações independentes** (veja "Resultado"). Nenhuma delas foi feita na máquina de cada integrante do grupo.

### Resultado — duas verificações independentes

| | Verificação 1: ambiente do Claude (assistente de IA) | Verificação 2: Google Colab |
|---|---|---|
| Como foi feita | `javac` e `java` com os arquivos `.java` desta pasta (o teste detalhado contra uma cópia do enum do PR #13) | Cópia dos mesmos testes colada numa célula do Colab, com mensagens simplificadas (sem acentos e sem os comentários do cabeçalho) |
| `TesteEnums.java` | 10 de 10 passaram | 10 de 10 passaram (Print 1) |
| `TesteModalidadePagamentoDetalhado.java` (enum do PR #13) | 24 de 24 passaram | 24 de 24 passaram (Print 2) |
| Evidência | Saída do terminal, sem print | Prints abaixo |

A verificação 2 (Colab) é uma conferência independente da verificação 1: outro ambiente, outra execução, mesmos resultados.

### Prints da verificação 2 (Google Colab)

**Print 1 — TesteEnums.java: 10 verificações, 10 passaram**

![Print 1 - TesteEnums no Google Colab](EventTix%20Codigo/testes/evidencia-1-teste-enums-colab.png)

**Print 2 — TesteModalidadePagamentoDetalhado.java (com o enum do PR #13): 24 verificações, 24 passaram**

![Print 2 - TesteModalidadePagamentoDetalhado no Google Colab](EventTix%20Codigo/testes/evidencia-2-teste-modalidade-detalhado-colab.png)

### Como rodar (dentro da pasta `EventTix Codigo`)

    javac objetos/StatusPedido.java objetos/ModalidadePagamento.java testes/TesteEnums.java -d out
    java -cp out TesteEnums
