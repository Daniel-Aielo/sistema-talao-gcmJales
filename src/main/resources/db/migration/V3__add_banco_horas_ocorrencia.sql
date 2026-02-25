-- V3: Adicionar suporte a ocorrencias no banco de horas
-- Permite que o banco de horas seja alimentado tanto por trocas quanto por ocorrencias

-- Adicionar coluna para indicar se gera debito (default true para manter compatibilidade)
ALTER TABLE banco_horas ADD COLUMN IF NOT EXISTS gera_debito BOOLEAN NOT NULL DEFAULT true;

-- Adicionar coluna para vincular a ocorrencia de origem
ALTER TABLE banco_horas ADD COLUMN IF NOT EXISTS ocorrencia_origem_id BIGINT;

-- Adicionar FK para escala_ocorrencias
ALTER TABLE banco_horas
ADD CONSTRAINT fk_banco_horas_ocorrencia
FOREIGN KEY (ocorrencia_origem_id)
REFERENCES escala_ocorrencias(id) ON DELETE SET NULL;

-- Tornar troca_origem_id nullable (agora pode vir de ocorrencia OU troca)
ALTER TABLE banco_horas ALTER COLUMN troca_origem_id DROP NOT NULL;

-- Indice para consultas por ocorrencia
CREATE INDEX IF NOT EXISTS idx_banco_horas_ocorrencia ON banco_horas(ocorrencia_origem_id);

-- Indice para consultas por gera_debito
CREATE INDEX IF NOT EXISTS idx_banco_horas_gera_debito ON banco_horas(gera_debito);
