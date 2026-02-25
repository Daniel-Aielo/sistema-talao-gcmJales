-- Script para atualizar a tabela viaturas com os novos campos
-- Execute este script no PostgreSQL

-- Adicionar novos campos na tabela viaturas
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS marca VARCHAR(255);
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS cor VARCHAR(255);
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS ano_fabricacao INTEGER;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS ano_modelo INTEGER;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS chassi VARCHAR(255);
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS renavam VARCHAR(255);
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS km_atual INTEGER;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS data_aquisicao DATE;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS vencimento_licenciamento DATE;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS vencimento_seguro DATE;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS km_proxima_troca_oleo INTEGER;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS km_proxima_revisao INTEGER;
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS data_proxima_revisao DATE;

-- Adicionar coluna status com valor padrão
ALTER TABLE viaturas ADD COLUMN IF NOT EXISTS status VARCHAR(50) DEFAULT 'OPERACIONAL' NOT NULL;

-- Atualizar registros existentes para terem status OPERACIONAL
UPDATE viaturas SET status = 'OPERACIONAL' WHERE status IS NULL;

-- Criar tabela de abastecimentos
CREATE TABLE IF NOT EXISTS abastecimentos (
    id BIGSERIAL PRIMARY KEY,
    viatura_id BIGINT NOT NULL REFERENCES viaturas(id),
    data_hora TIMESTAMP NOT NULL,
    litros DECIMAL(10,2) NOT NULL,
    valor_total DECIMAL(10,2),
    preco_litro DECIMAL(10,3),
    km_atual INTEGER NOT NULL,
    posto VARCHAR(255),
    nota_fiscal VARCHAR(255),
    tipo_combustivel VARCHAR(50) NOT NULL DEFAULT 'GASOLINA',
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    observacao VARCHAR(500)
);

-- Criar tabela de equipamentos da viatura
CREATE TABLE IF NOT EXISTS viatura_equipamentos (
    id BIGSERIAL PRIMARY KEY,
    viatura_id BIGINT NOT NULL REFERENCES viaturas(id),
    tipo VARCHAR(50) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    patrimonio VARCHAR(255),
    numero_serie VARCHAR(255),
    data_instalacao DATE,
    data_validade DATE,
    operacional BOOLEAN NOT NULL DEFAULT TRUE,
    observacao VARCHAR(500)
);

-- Criar índices para performance
CREATE INDEX IF NOT EXISTS idx_abastecimentos_viatura ON abastecimentos(viatura_id);
CREATE INDEX IF NOT EXISTS idx_abastecimentos_data ON abastecimentos(data_hora);
CREATE INDEX IF NOT EXISTS idx_equipamentos_viatura ON viatura_equipamentos(viatura_id);
CREATE INDEX IF NOT EXISTS idx_viaturas_status ON viaturas(status);

-- Verificar se as alterações foram aplicadas
SELECT column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_name = 'viaturas'
ORDER BY ordinal_position;
