-- Baseline das duas tabelas da entrega inicial. Não remove nem renomeia dados legados.
CREATE TABLE usuarios (
 id BIGSERIAL PRIMARY KEY, nome VARCHAR(120) NOT NULL,
 email VARCHAR(180) NOT NULL UNIQUE, senha VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL
);
CREATE TABLE servicos (
 id BIGSERIAL PRIMARY KEY, nome VARCHAR(100) NOT NULL, descricao VARCHAR(500) NOT NULL,
 categoria VARCHAR(80) NOT NULL, preco NUMERIC(10,2) NOT NULL, disponivel BOOLEAN NOT NULL
);
