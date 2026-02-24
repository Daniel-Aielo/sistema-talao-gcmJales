-- =====================================================
-- V2__add_performance_indexes.sql
-- Indices para otimizacao de performance
-- Executar apos a criacao das tabelas
-- =====================================================

-- === INDICES PARA TALOES ===

-- Status e ordenacao por data (consulta mais frequente)
CREATE INDEX IF NOT EXISTS idx_talao_status_data
ON taloes(status, data_hora_abertura DESC);

-- Filtro por operador
CREATE INDEX IF NOT EXISTS idx_talao_operador
ON taloes(operador_id);

-- Filtro por natureza
CREATE INDEX IF NOT EXISTS idx_talao_natureza
ON taloes(natureza_id);

-- Filtro por viatura
CREATE INDEX IF NOT EXISTS idx_talao_viatura
ON taloes(viatura_id);

-- Filtro por GCM solicitante
CREATE INDEX IF NOT EXISTS idx_talao_gcm
ON taloes(gcm_id);

-- Busca por numero do talao
CREATE INDEX IF NOT EXISTS idx_talao_numero
ON taloes(numero);

-- Indice composto para filtros comuns na listagem
CREATE INDEX IF NOT EXISTS idx_talao_filtros_completo
ON taloes(status, operador_id, natureza_id, viatura_id, data_hora_abertura DESC);

-- Data de abertura para relatorios por periodo
CREATE INDEX IF NOT EXISTS idx_talao_data_abertura
ON taloes(data_hora_abertura DESC);

-- Data de fechamento
CREATE INDEX IF NOT EXISTS idx_talao_data_fechamento
ON taloes(data_hora_fechamento DESC);


-- === INDICES PARA GCMs ===

-- Listagem de ativos ordenados
CREATE INDEX IF NOT EXISTS idx_gcm_ativo_nome
ON gcms(ativo, nome);

-- Busca por matricula
CREATE INDEX IF NOT EXISTS idx_gcm_matricula
ON gcms(matricula);

-- Busca por CPF
CREATE INDEX IF NOT EXISTS idx_gcm_cpf
ON gcms(cpf);

-- Filtro por situacao
CREATE INDEX IF NOT EXISTS idx_gcm_situacao
ON gcms(situacao);

-- Filtro por posto
CREATE INDEX IF NOT EXISTS idx_gcm_posto
ON gcms(posto);

-- Filtro por lotacao
CREATE INDEX IF NOT EXISTS idx_gcm_lotacao
ON gcms(lotacao);

-- Alertas: porte de arma vencendo
CREATE INDEX IF NOT EXISTS idx_gcm_validade_porte
ON gcms(validade_porte) WHERE possui_porte_arma = true;

-- Alertas: CNH vencendo
CREATE INDEX IF NOT EXISTS idx_gcm_cnh_validade
ON gcms(cnh_validade);


-- === INDICES PARA VIATURAS ===

-- Listagem de ativas ordenadas
CREATE INDEX IF NOT EXISTS idx_viatura_ativo_prefixo
ON viaturas(ativo, prefixo);

-- Busca por placa
CREATE INDEX IF NOT EXISTS idx_viatura_placa
ON viaturas(placa);

-- Filtro por status
CREATE INDEX IF NOT EXISTS idx_viatura_status
ON viaturas(status);

-- Alertas: licenciamento vencendo
CREATE INDEX IF NOT EXISTS idx_viatura_licenciamento
ON viaturas(vencimento_licenciamento);

-- Alertas: seguro vencendo
CREATE INDEX IF NOT EXISTS idx_viatura_seguro
ON viaturas(vencimento_seguro);


-- === INDICES PARA USUARIOS ===

-- Busca por login (autenticacao)
CREATE INDEX IF NOT EXISTS idx_usuario_login
ON usuarios(login);

-- Listagem de ativos
CREATE INDEX IF NOT EXISTS idx_usuario_ativo
ON usuarios(ativo);


-- === INDICES PARA NATUREZAS ===

-- Listagem de ativas ordenadas por codigo
CREATE INDEX IF NOT EXISTS idx_natureza_ativo_codigo
ON naturezas(ativo, codigo);

-- Filtro por grupo
CREATE INDEX IF NOT EXISTS idx_natureza_grupo
ON naturezas(grupo_id);


-- === INDICES PARA TALAO_ENVOLVIDOS ===

-- Busca por talao
CREATE INDEX IF NOT EXISTS idx_envolvido_talao
ON talao_envolvidos(talao_id);

-- Busca por CPF (verificar reincidencia)
CREATE INDEX IF NOT EXISTS idx_envolvido_cpf
ON talao_envolvidos(cpf) WHERE cpf IS NOT NULL;

-- Busca por RG (verificar reincidencia)
CREATE INDEX IF NOT EXISTS idx_envolvido_rg
ON talao_envolvidos(rg) WHERE rg IS NOT NULL;


-- === INDICES PARA TALAO_GUARNICAO ===

CREATE INDEX IF NOT EXISTS idx_guarnicao_talao
ON talao_guarnicao(talao_id);

CREATE INDEX IF NOT EXISTS idx_guarnicao_gcm
ON talao_guarnicao(gcm_id);


-- === INDICES PARA TALAO_HISTORICO ===

CREATE INDEX IF NOT EXISTS idx_historico_talao_data
ON talao_historico(talao_id, data_hora DESC);


-- === INDICES PARA TALAO_ANEXOS ===

CREATE INDEX IF NOT EXISTS idx_anexo_talao
ON talao_anexos(talao_id);


-- === INDICES PARA TALAO_VINCULOS ===

CREATE INDEX IF NOT EXISTS idx_vinculo_talao_origem
ON talao_vinculos(talao_origem_id);

CREATE INDEX IF NOT EXISTS idx_vinculo_talao_destino
ON talao_vinculos(talao_destino_id);


-- === INDICES PARA ABASTECIMENTOS ===

CREATE INDEX IF NOT EXISTS idx_abastecimento_viatura
ON abastecimentos(viatura_id);

CREATE INDEX IF NOT EXISTS idx_abastecimento_data
ON abastecimentos(data_abastecimento DESC);


-- === INDICES PARA MANUTENCOES ===

CREATE INDEX IF NOT EXISTS idx_manutencao_viatura
ON manutencoes(viatura_id);

CREATE INDEX IF NOT EXISTS idx_manutencao_data
ON manutencoes(data_entrada DESC);

CREATE INDEX IF NOT EXISTS idx_manutencao_status
ON manutencoes(status);


-- === INDICES PARA ESCALAS ===

CREATE INDEX IF NOT EXISTS idx_escala_data
ON escalas(data_escala DESC);

CREATE INDEX IF NOT EXISTS idx_escala_turno
ON escalas(turno_id);


-- === INDICES PARA TURNOS ===

CREATE INDEX IF NOT EXISTS idx_turno_ativo
ON turnos(ativo);


-- =====================================================
-- ANALYZE para atualizar estatisticas do PostgreSQL
-- =====================================================
ANALYZE taloes;
ANALYZE gcms;
ANALYZE viaturas;
ANALYZE usuarios;
ANALYZE naturezas;
ANALYZE talao_envolvidos;
