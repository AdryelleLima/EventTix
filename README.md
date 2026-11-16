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
