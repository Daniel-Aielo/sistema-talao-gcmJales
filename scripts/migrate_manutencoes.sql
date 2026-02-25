-- Script de migração para adicionar novas colunas na tabela manutencoes
-- Execute este script no PostgreSQL antes de reiniciar a aplicação

-- Adicionar novas colunas
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS categoria VARCHAR(255);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS prioridade VARCHAR(255);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS data_previsao DATE;
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS km_previsao INTEGER;
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS numeronf VARCHAR(255);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS numeroos VARCHAR(255);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS pecas_trocadas VARCHAR(2000);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS garantia_meses INTEGER;
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS garantia_ate DATE;
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS solicitante VARCHAR(255);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS aprovado_por VARCHAR(255);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS foto_comprovante BYTEA;
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS foto_content_type VARCHAR(255);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS observacoes VARCHAR(1000);
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS criado_em TIMESTAMP;
ALTER TABLE manutencoes ADD COLUMN IF NOT EXISTS atualizado_em TIMESTAMP;

-- Atualizar registros existentes com valores padrão
UPDATE manutencoes SET categoria = 'CORRETIVA' WHERE categoria IS NULL;
UPDATE manutencoes SET prioridade = 'MEDIA' WHERE prioridade IS NULL;
UPDATE manutencoes SET criado_em = NOW() WHERE criado_em IS NULL;
UPDATE manutencoes SET atualizado_em = NOW() WHERE atualizado_em IS NULL;

-- Aumentar tamanho do campo descricao se necessário
ALTER TABLE manutencoes ALTER COLUMN descricao TYPE VARCHAR(2000);
