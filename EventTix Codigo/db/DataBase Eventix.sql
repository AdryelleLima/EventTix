CREATE DATABASE IF NOT EXISTS eventtix
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE eventtix;

-- 1. Base de usuários (herança por tabela/JOIN)
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(180) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    tipo VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT PRIMARY KEY,
    nome_completo VARCHAR(180) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(25),
    date_nascimento DATE,
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS promotores (
    id BIGINT PRIMARY KEY,
    razao_social VARCHAR(180) NOT NULL,
    cnpj VARCHAR(18) NOT NULL UNIQUE,
    CONSTRAINT fk_promotor_usuario FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS administradores (
    id BIGINT PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    CONSTRAINT fk_administrador_usuario FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- 2. Eventos e lotes de ingresso
CREATE TABLE IF NOT EXISTS eventos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(180) NOT NULL,
    data_hora DATETIME NOT NULL,
    local VARCHAR(180) NOT NULL,
    capacidade_maxima INT NOT NULL,
    classificacao_etaria INT NOT NULL,
    promotor_id BIGINT NULL,
    CONSTRAINT fk_evento_promotor FOREIGN KEY (promotor_id) REFERENCES promotores(id)
);

CREATE TABLE IF NOT EXISTS lotes_ingresso (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    preco_base DECIMAL(10, 2) NOT NULL,
    quantidade_disponivel INT NOT NULL,
    evento_id BIGINT NULL,
    CONSTRAINT fk_lote_evento FOREIGN KEY (evento_id) REFERENCES eventos(id)
);

-- 3. Pedidos, itens, pagamentos e ingressos
CREATE TABLE IF NOT EXISTS pedidos_compra (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    data_criacao DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    subtotal_itens DECIMAL(10, 2) NOT NULL,
    taxa_conveniencia DECIMAL(10, 2) NOT NULL,
    valor_total DECIMAL(10, 2) NOT NULL,
    cliente_id BIGINT NOT NULL,
    evento_id BIGINT NOT NULL,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_pedido_evento FOREIGN KEY (evento_id) REFERENCES eventos(id)
);

CREATE TABLE IF NOT EXISTS itens_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_compra_id BIGINT NOT NULL,
    lote_ingresso_id BIGINT NOT NULL,
    quantidade INT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_item_pedido FOREIGN KEY (pedido_compra_id) REFERENCES pedidos_compra(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_lote FOREIGN KEY (lote_ingresso_id) REFERENCES lotes_ingresso(id)
);

CREATE TABLE IF NOT EXISTS pagamentos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    valor_total_cobrado DECIMAL(10, 2) NOT NULL,
    modalidade VARCHAR(30) NOT NULL,
    status_transacao VARCHAR(30) NOT NULL,
    pedido_compra_id BIGINT UNIQUE NULL,
    CONSTRAINT fk_pagamento_pedido FOREIGN KEY (pedido_compra_id) REFERENCES pedidos_compra(id)
);

CREATE TABLE IF NOT EXISTS ingressos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    qr_code VARCHAR(100) UNIQUE,
    impresso BOOLEAN NOT NULL DEFAULT FALSE,
    utilizado BOOLEAN NOT NULL DEFAULT FALSE,
    nome_participante VARCHAR(150) NOT NULL,
    cpf_participante VARCHAR(14) NOT NULL,
    data_nasc_participante DATE NOT NULL,
    lote_ingresso_id BIGINT NULL,
    item_pedido_id BIGINT NULL,
    CONSTRAINT fk_ingresso_lote FOREIGN KEY (lote_ingresso_id) REFERENCES lotes_ingresso(id),
    CONSTRAINT fk_ingresso_item_pedido FOREIGN KEY (item_pedido_id) REFERENCES itens_pedido(id)
);

-- 4. Administrador padrao
-- O diagrama de casos de uso nao preve cadastro de administrador pela tela (so "Cadastrar-se" do
-- cliente e "Manter cadastro de promotor"). Por isso ele nasce junto com o banco.
-- Acesso: admin@eventtix.com / admin123  (troque a senha depois da apresentacao)
INSERT IGNORE INTO usuarios (email, senha, tipo) VALUES ('admin@eventtix.com', 'admin123', 'administrador');
INSERT IGNORE INTO administradores (id, login) SELECT id, 'admin' FROM usuarios WHERE email = 'admin@eventtix.com';


-- 5. Ajustes em tabelas que ja existiam (bancos criados por versoes anteriores deste script).
-- O CREATE TABLE IF NOT EXISTS nao altera tabelas prontas; estes comandos podem rodar sempre.
-- Evento agora guarda data E horario (LocalDateTime). Eventos antigos ficam com 00:00.
ALTER TABLE eventos MODIFY data_hora DATETIME NOT NULL;
