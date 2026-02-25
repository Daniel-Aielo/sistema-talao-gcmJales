-- Migracao: Expansao da tabela GCM
-- Data: 21/02/2026
-- Descricao: Adiciona novos campos para ficha funcional completa do agente

-- Dados Funcionais
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS posto VARCHAR(30) DEFAULT 'GCM';
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS situacao VARCHAR(30) DEFAULT 'ATIVO';
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS data_admissao DATE;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS lotacao VARCHAR(255);

-- Dados Pessoais
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS cpf VARCHAR(14);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS rg VARCHAR(20);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS orgao_expedidor VARCHAR(20);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS data_nascimento DATE;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS telefone VARCHAR(20);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS email VARCHAR(100);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS endereco VARCHAR(500);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS tipo_sanguineo VARCHAR(10);

-- Controle de Armamento
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS possui_porte_arma BOOLEAN DEFAULT false;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS validade_porte DATE;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS arma_modelo VARCHAR(255);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS arma_calibre VARCHAR(255);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS arma_numero_serie VARCHAR(255);

-- CNH
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS cnh_categoria VARCHAR(5);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS cnh_validade DATE;

-- Avaliacoes e Treinamentos
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS ultima_avaliacao_psicologica DATE;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS proxima_avaliacao_psicologica DATE;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS ultimo_treinamento_tiro DATE;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS proximo_treinamento_tiro DATE;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS apto_servico_armado BOOLEAN DEFAULT false;

-- Contato de Emergencia
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS contato_emergencia_nome VARCHAR(100);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS contato_emergencia_telefone VARCHAR(20);
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS contato_emergencia_parentesco VARCHAR(50);

-- Observacoes
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS observacoes VARCHAR(1000);

-- Foto
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS foto_dados BYTEA;
ALTER TABLE gcms ADD COLUMN IF NOT EXISTS foto_tipo VARCHAR(50);

-- Atualizar registros existentes com valores padrao
UPDATE gcms SET posto = 'GCM' WHERE posto IS NULL;
UPDATE gcms SET situacao = 'ATIVO' WHERE situacao IS NULL;
UPDATE gcms SET possui_porte_arma = false WHERE possui_porte_arma IS NULL;
UPDATE gcms SET apto_servico_armado = false WHERE apto_servico_armado IS NULL;

-- Confirmar
SELECT 'Migracao GCM v2 concluida com sucesso!' as status;
