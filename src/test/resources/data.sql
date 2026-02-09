-- Manter os schedulers DESLIGADOS nos testes (evita side effects)
INSERT INTO parametro (chave, valor) VALUES ('SCHEDULER_ATIVO', 'false');

-- Deixar CRONs prontos (opcional)
INSERT INTO parametro (chave, valor) VALUES ('CRON_DESBLOQUEIO', '0 40 7 * * MON-FRI');
INSERT INTO parametro (chave, valor) VALUES ('CRON_BLOQUEIO',    '0 50 16 * * MON-FRI');