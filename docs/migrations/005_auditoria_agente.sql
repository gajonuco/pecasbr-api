-- 005_auditoria_agente.sql
--
-- Histórico de auditoria do agente de IA, com retenção de 90 dias
-- (ver docs/adr/0004-auditoria-do-agente.md).
--
-- Executar manualmente em dev (ddl-auto=validate) antes de subir a API,
-- e em produção antes da publicação.

CREATE TABLE tbl_auditoria_agente (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    criado_em   DATETIME(6)  NOT NULL,
    session_id  VARCHAR(100) NOT NULL,
    cliente     VARCHAR(255) NULL,
    mensagem    TEXT         NULL,
    resultados  TEXT         NULL,
    resposta    TEXT         NULL,
    acoes       TEXT         NULL,
    erro        VARCHAR(100) NULL,
    modelo      VARCHAR(100) NULL,
    duracao_ms  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_auditoria_criado_em (criado_em),
    INDEX idx_auditoria_sessao (session_id),
    INDEX idx_auditoria_cliente (cliente)
) DEFAULT CHARSET = utf8mb4;

-- Rollback: DROP TABLE tbl_auditoria_agente;
