# 🎟️ EventTix — Sistema Integrado de Venda e Gestão de Ingressos

> **Projeto Interdisciplinar Integrador — Final do 2º Semestre**  
> **Curso:** Análise e Desenvolvimento de Sistemas (ADS) — Faculdade de Tecnologia SENAC Blumenau  
> **Data:** 2026/02  
> **Avaliação:** Projeto prático e teórico decisivo para a composição da nota final das disciplinas do 2º semestre.

---

## 📌 1. Visão Geral e Proposta do Projeto

O **EventTix** é uma plataforma digital desenvolvida para intermediar e otimizar a comercialização de ingressos entre organizadores de eventos (promotores) e o público consumidor (clientes).

### 💡 Problema a Resolver
A comercialização descentralizada ou informal de ingressos enfrenta falhas graves de controle operacional, financeiro e legal:
* **Overbooking e Falha de Concorrência:** Compras simultâneas que excedem a capacidade máxima do evento ou do lote por falta de controle transacional atômico.
* **Riscos Legais e Segurança Etária:** Descumprimento das normas da classificação indicativa previstas no Estatuto da Criança e do Adolescente (ECA - Arts. 75 e 258), expondo promotores a multas e sanções.
* **Falta de Transparência Financeira:** Exigências jurisprudenciais (STJ) quanto à descriminação transparente da taxa de conveniência de 10% e conciliação de receitas por promotor.

### 🎯 Solução Proposta
O EventTix automatiza o ciclo completo de vendas com regras de negócio rígidas:
1. **Verificação Automática de Censura Etária:** Validação da data de nascimento do cliente contra a classificação indicativa do evento no momento da compra.
2. **Prevenção Atômica de Overbooking:** Controle rigoroso de estoque por lotes e baixa transacional automatizada.
3. **Cálculo Transparente de Taxa de Conveniência:** Aplicação destacada da taxa de 10% sobre o subtotal da compra.
4. **Segurança no Acesso:** Emissão de bilhetes com QR Code dinâmico/único enviados por e-mail e suporte à impressão em totens presenciais.

---

## 👥 Autores do Projeto

* **Júlia L. Barbosa**
* **Hayanne Amaral**
* **Bruna B. Marcelino**
* **Matheus M. Samp**
* **Rafael Ribeiro**

---

## 🏗️ Modelagem e Engenharia de Software (UML & Banco de Dados)

O projeto foi estruturado com base nas boas práticas de **Programação Orientada a Objetos (POO)** e **Engenharia de Requisitos**, utilizando a Linguagem de Modelagem Unificada (**UML**) e modelagem relacional de banco de dados.

### 📐 1. Diagrama de Casos de Uso
Mapeia as interações entre os atores do sistema:
* **Usuário (Abstrato):** Autenticação genérica.
* **Cliente:** Cadastro, criação de pedidos, validação de censura, pagamento, recebimento de QR Code e impressão no totem.
* **Promotor:** Cadastro de eventos, configuração de lotes e consulta de vendas.
* **Administrador:** Emissão de relatórios financeiros consolidados por promotor e período.

### 📐 2. Diagrama de Classes
Define a estrutura orientada a objetos da aplicação:
* **Herança:** `Usuario` (abstrata) $\rightarrow$ `Cliente`, `Promotor`, `Administrador`.
* **Composições Fortes:** `Evento` (1) $\rightarrow$ `LoteIngresso` ($1..*$) | `PedidoCompra` (1) $\rightarrow$ `ItemPedido` ($1..*$) e `Ingresso` ($1..*$).
* **Agregações e Associações:** `PedidoCompra` $\rightarrow$ `Pagamento` ($0..1$).
* **Enumeradores:** `StatusPedido` (`AGUARDANDO_PAGAMENTO`, `APROVADO`, `CANCELADO`) e `ModalidadePagamento` (`PIX`, `CREDITO`).

### 📐 3. Diagrama de Sequência
Modelagem temporal do fluxo principal de checkout de ingressos:
* Inclusão dos quadros de exceção `«break»` (idade < censura e quantidade > disponível em estoque).
* Fragmento `«alt»` para aprovação ou recusa do pagamento.
* Fragmento `«opt»` para fluxo opcional de impressão de bilhete físico no totem.

---

## 🗄️ Modelo Relacional do Banco de Dados (DDL)

O modelo relacional adota a estratégia **Joined Table** (Tabela por Subclasse) para a hierarquia da classe `Usuario`.

```sql
-- 1. Tabela Base: Usuario (Classe Abstrata)
CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL
);

-- 2. Herança: Cliente
CREATE TABLE cliente (
    usuario_id BIGINT PRIMARY KEY,
    nome_completo VARCHAR(255) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20),
    data_nascimento DATE NOT NULL,
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- 3. Herança: Promotor
CREATE TABLE promotor (
    usuario_id BIGINT PRIMARY KEY,
    razao_social VARCHAR(255) NOT NULL,
    cnpj VARCHAR(18) NOT NULL UNIQUE,
    CONSTRAINT fk_promotor_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- 4. Herança: Administrador
CREATE TABLE administrador (
    usuario_id BIGINT PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    CONSTRAINT fk_administrador_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- 5. Tabela: Evento
CREATE TABLE evento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotor_id BIGINT NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    data_hora DATETIME NOT NULL,
    local VARCHAR(255) NOT NULL,
    capacidade_maxima INT NOT NULL,
    censura INT NOT NULL,
    CONSTRAINT fk_evento_promotor FOREIGN KEY (promotor_id) REFERENCES promotor(usuario_id)
);

-- 6. Tabela: LoteIngresso
CREATE TABLE lote_ingresso (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    evento_id BIGINT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    preco_base DECIMAL(10, 2) NOT NULL,
    quantidade_disponivel INT NOT NULL,
    CONSTRAINT fk_lote_evento FOREIGN KEY (evento_id) REFERENCES evento(id) ON DELETE CASCADE
);

-- 7. Tabela: PedidoCompra
CREATE TABLE pedido_compra (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id BIGINT NOT NULL,
    data_criacao DATE NOT NULL,
    status ENUM('AGUARDANDO_PAGAMENTO', 'APROVADO', 'CANCELADO') NOT NULL DEFAULT 'AGUARDANDO_PAGAMENTO',
    valor_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(usuario_id)
);

-- 8. Tabela: ItemPedido
CREATE TABLE item_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    lote_id BIGINT NOT NULL,
    quantidade INT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_item_pedido FOREIGN KEY (pedido_id) REFERENCES pedido_compra(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_lote FOREIGN KEY (lote_id) REFERENCES lote_ingresso(id)
);

-- 9. Tabela: Pagamento
CREATE TABLE pagamento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT UNIQUE NOT NULL,
    valor_total_cobrado DECIMAL(10, 2) NOT NULL,
    modalidade ENUM('PIX', 'CREDITO') NOT NULL,
    status_transacao VARCHAR(50) NOT NULL,
    CONSTRAINT fk_pagamento_pedido FOREIGN KEY (pedido_id) REFERENCES pedido_compra(id) ON DELETE CASCADE
);

-- 10. Tabela: Ingresso
CREATE TABLE ingresso (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    qr_code VARCHAR(255) NOT NULL UNIQUE,
    impresso BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_ingresso_pedido FOREIGN KEY (pedido_id) REFERENCES pedido_compra(id) ON DELETE CASCADE
);
```

---

## 🛠️ Tecnologias e Conceitos Aplicados

* **Linguagem de Modelagem:** UML (Astah / StarUML)
* **Banco de Dados:** MySQL / PostgreSQL (SQL Relacional)
* **Conceitos de Engenharia de Software:** 
  * Programação Orientada a Objetos (POO - Herança, Encapsulamento, Polimorfismo, Abstração)
  * Mapeamento Objeto-Relacional (ORM) / Modelo ER
  * Regras de Negócio e Tratamento Transacional de Estoque

---

## 🎓 Impacto Acadêmico

Este projeto integra o aprendizado interdisciplinar do **2º Semestre do curso de ADS da Faculdade SENAC Blumenau**, servindo como avaliação principal para a consolidação de competências em modelagem de software, orientação a objetos e bancos de dados relacionais.
