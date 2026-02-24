-- Migração: Converter perfil OPERADOR para AGENTE
-- OPERADOR foi removido do enum Perfil pois operadores são agentes escalados

-- 1. Dropar a CHECK CONSTRAINT antiga que lista os valores do enum
ALTER TABLE usuarios DROP CONSTRAINT IF EXISTS usuarios_perfil_check;

-- 2. Converter OPERADOR para AGENTE
UPDATE usuarios SET perfil = 'AGENTE' WHERE perfil = 'OPERADOR';
