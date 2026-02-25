-- Migração: Converter perfil OPERADOR para AGENTE
-- OPERADOR foi removido do enum Perfil pois operadores são agentes escalados

-- 1. Dropar a CHECK CONSTRAINT antiga que lista os valores do enum
ALTER TABLE usuarios DROP CONSTRAINT IF EXISTS usuarios_perfil_check;

-- 2. Converter OPERADOR para AGENTE
UPDATE usuarios SET perfil = 'AGENTE' WHERE perfil = 'OPERADOR';

-- ============================================================================
-- Migração: Banco de Horas - Suporte a Ocorrencias
-- Permite que o banco de horas seja alimentado tanto por trocas quanto por ocorrencias
-- ============================================================================

-- Adicionar coluna para indicar se gera debito (default true para manter compatibilidade)
ALTER TABLE banco_horas ADD COLUMN IF NOT EXISTS gera_debito BOOLEAN NOT NULL DEFAULT true;

-- Adicionar coluna para vincular a ocorrencia de origem
ALTER TABLE banco_horas ADD COLUMN IF NOT EXISTS ocorrencia_origem_id BIGINT;

-- Tornar troca_origem_id nullable (agora pode vir de ocorrencia OU troca)
ALTER TABLE banco_horas ALTER COLUMN troca_origem_id DROP NOT NULL;

-- Indices para consultas (IF NOT EXISTS evita erro se ja existir)
CREATE INDEX IF NOT EXISTS idx_banco_horas_ocorrencia ON banco_horas(ocorrencia_origem_id);
CREATE INDEX IF NOT EXISTS idx_banco_horas_gera_debito ON banco_horas(gera_debito);
