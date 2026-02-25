-- Script para adicionar suporte a ocorrencias no banco de horas
-- Execute este script no PostgreSQL antes de usar a nova funcionalidade

-- Adicionar coluna para indicar se gera debito
ALTER TABLE banco_horas ADD COLUMN IF NOT EXISTS gera_debito BOOLEAN NOT NULL DEFAULT true;

-- Adicionar coluna para vincular a ocorrencia de origem
ALTER TABLE banco_horas ADD COLUMN IF NOT EXISTS ocorrencia_origem_id BIGINT;

-- Adicionar FK para escala_ocorrencias (ignorar erro se ja existir)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_banco_horas_ocorrencia') THEN
        ALTER TABLE banco_horas
        ADD CONSTRAINT fk_banco_horas_ocorrencia
        FOREIGN KEY (ocorrencia_origem_id)
        REFERENCES escala_ocorrencias(id) ON DELETE SET NULL;
    END IF;
END $$;

-- Tornar troca_origem_id nullable (agora pode vir de ocorrencia OU troca)
ALTER TABLE banco_horas ALTER COLUMN troca_origem_id DROP NOT NULL;

-- Indices para performance
CREATE INDEX IF NOT EXISTS idx_banco_horas_ocorrencia ON banco_horas(ocorrencia_origem_id);
CREATE INDEX IF NOT EXISTS idx_banco_horas_gera_debito ON banco_horas(gera_debito);

-- Verificar resultado
SELECT column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_name = 'banco_horas'
ORDER BY ordinal_position;
