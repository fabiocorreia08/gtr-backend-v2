-- Tabela exatamente como sua entidade JPA espera:
-- @Table(name = "parametro")
-- @Id private String chave;
-- private String valor;

CREATE TABLE IF NOT EXISTS parametro (
    chave      VARCHAR(100) PRIMARY KEY,
    valor      VARCHAR(255) NOT NULL
);