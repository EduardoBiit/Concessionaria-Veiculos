-- AutoCRM - esquema do banco (MySQL 8). Rode no Workbench com o banco autocrm selecionado.
CREATE DATABASE IF NOT EXISTS autocrm CHARACTER SET utf8mb4;
USE autocrm;

DROP TABLE IF EXISTS anexo;
DROP TABLE IF EXISTS oportunidade;
DROP TABLE IF EXISTS veiculo;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS usuario;

CREATE TABLE cliente (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    telefone      VARCHAR(30)  NOT NULL,
    email         VARCHAR(120) NOT NULL,
    classificacao VARCHAR(20)  NOT NULL,
    foto_caminho  VARCHAR(255) NULL          -- caminho da foto em disco (Parte 2)
);

CREATE TABLE veiculo (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    modelo VARCHAR(80) NOT NULL,
    ano    INT         NOT NULL,
    marca  VARCHAR(60) NOT NULL,
    cor    VARCHAR(40) NULL,
    preco  INT         NOT NULL
);

CREATE TABLE oportunidade (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id     INT          NOT NULL,
    veiculo        VARCHAR(120) NOT NULL,
    tipo           VARCHAR(40)  NOT NULL,
    valor_estimado INT          NOT NULL,
    status         VARCHAR(30)  NOT NULL,    -- nome do enum Status
    data_prevista  VARCHAR(10)  NOT NULL,
    CONSTRAINT fk_oportunidade_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente(id) ON DELETE CASCADE
);

CREATE TABLE usuario (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    login      VARCHAR(50)  NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,        -- nunca a senha em texto
    perfil     VARCHAR(20)  NOT NULL         -- ADMINISTRADOR ou VENDEDOR
);

CREATE TABLE anexo (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome_original VARCHAR(255) NOT NULL,
    caminho       VARCHAR(255) NOT NULL,
    tamanho_bytes BIGINT       NOT NULL,
    data_upload   DATETIME     NOT NULL,
    cliente_id      INT NULL,
    oportunidade_id INT NULL,
    CONSTRAINT fk_anexo_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente(id) ON DELETE CASCADE,
    CONSTRAINT fk_anexo_oportunidade FOREIGN KEY (oportunidade_id)
        REFERENCES oportunidade(id) ON DELETE CASCADE
);
