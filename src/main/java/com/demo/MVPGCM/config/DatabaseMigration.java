package com.demo.MVPGCM.config;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Executa migrações de banco de dados na inicialização da aplicação.
 * Adiciona colunas novas de forma segura (IF NOT EXISTS).
 */
@Slf4j
@Component
@Order(1)
public class DatabaseMigration implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        log.info("=== Executando migrações de banco de dados ===");

        migrateUsuarios();  // DEVE SER PRIMEIRO - corrige enums antes de carregar entidades
        migrateNaturezas();
        migrateManutencoes();
        migrateGcms();
        migrateConvocacoes(); // Corrige tipos de colunas
        migrateNaturezasAcentos(); // Corrige acentos nos nomes

        log.info("=== Migrações concluídas ===");
    }

    private void migrateUsuarios() {
        // Converter perfil OPERADOR para AGENTE (OPERADOR foi removido do enum)
        try {
            int updated = jdbcTemplate.update("UPDATE usuarios SET perfil = 'AGENTE' WHERE perfil = 'OPERADOR'");
            if (updated > 0) {
                log.info("  [OK] {} usuario(s) com perfil OPERADOR convertido(s) para AGENTE", updated);
            }
        } catch (Exception e) {
            log.info("  [AVISO] Erro ao migrar perfis: {}", e.getMessage());
        }
        log.info("  [OK] Tabela usuarios verificada");
    }

    private void migrateNaturezas() {
        // Adicionar coluna nome à tabela naturezas
        addColumnIfNotExists("naturezas", "nome", "VARCHAR(200)");
        addColumnIfNotExists("naturezas", "codigo", "VARCHAR(4)");
        addColumnIfNotExists("naturezas", "grupo_id", "BIGINT");

        // Preencher nome a partir da descricao para registros existentes
        try {
            jdbcTemplate.update("UPDATE naturezas SET nome = descricao WHERE nome IS NULL");
        } catch (Exception e) {
            log.info("  [AVISO] Erro ao atualizar nome: {}", e.getMessage());
        }

        log.info("  [OK] Tabela naturezas atualizada");
    }

    private void migrateManutencoes() {
        // Adicionar novas colunas à tabela manutencoes
        addColumnIfNotExists("manutencoes", "categoria", "VARCHAR(255)");
        addColumnIfNotExists("manutencoes", "prioridade", "VARCHAR(255)");
        addColumnIfNotExists("manutencoes", "data_previsao", "DATE");
        addColumnIfNotExists("manutencoes", "km_previsao", "INTEGER");
        addColumnIfNotExists("manutencoes", "numeronf", "VARCHAR(255)");
        addColumnIfNotExists("manutencoes", "numeroos", "VARCHAR(255)");
        addColumnIfNotExists("manutencoes", "pecas_trocadas", "VARCHAR(2000)");
        addColumnIfNotExists("manutencoes", "garantia_meses", "INTEGER");
        addColumnIfNotExists("manutencoes", "garantia_ate", "DATE");
        addColumnIfNotExists("manutencoes", "solicitante", "VARCHAR(255)");
        addColumnIfNotExists("manutencoes", "aprovado_por", "VARCHAR(255)");
        addColumnIfNotExists("manutencoes", "foto_content_type", "VARCHAR(255)");
        addColumnIfNotExists("manutencoes", "observacoes", "VARCHAR(1000)");
        addColumnIfNotExists("manutencoes", "criado_em", "TIMESTAMP");
        addColumnIfNotExists("manutencoes", "atualizado_em", "TIMESTAMP");

        // Corrigir coluna foto_comprovante (pode ter sido criada com tipo errado)
        fixFotoComprovanteColumn();

        // Atualizar registros existentes com valores padrão
        jdbcTemplate.update("UPDATE manutencoes SET categoria = 'CORRETIVA' WHERE categoria IS NULL");
        jdbcTemplate.update("UPDATE manutencoes SET prioridade = 'MEDIA' WHERE prioridade IS NULL");
        jdbcTemplate.update("UPDATE manutencoes SET criado_em = NOW() WHERE criado_em IS NULL");
        jdbcTemplate.update("UPDATE manutencoes SET atualizado_em = NOW() WHERE atualizado_em IS NULL");

        log.info("  [OK] Tabela manutencoes atualizada");
    }

    private void fixFotoComprovanteColumn() {
        try {
            // Verificar se a coluna existe e tem o tipo correto
            String checkSql = "SELECT data_type FROM information_schema.columns " +
                             "WHERE table_name = 'manutencoes' AND column_name = 'foto_comprovante'";

            var results = jdbcTemplate.queryForList(checkSql);

            if (results.isEmpty()) {
                // Coluna não existe, criar com tipo correto
                jdbcTemplate.execute("ALTER TABLE manutencoes ADD COLUMN foto_comprovante BYTEA");
                log.info("  [OK] Coluna foto_comprovante criada");
            } else {
                String dataType = (String) results.get(0).get("data_type");
                if (!"bytea".equals(dataType)) {
                    // MIGRACAO SEGURA: Renomear coluna antiga, criar nova, migrar dados
                    log.warn("  [ATENCAO] Coluna foto_comprovante com tipo incorreto ({})", dataType);
                    log.warn("  [ATENCAO] Migracao segura: dados serao preservados em coluna de backup");

                    // 1. Verificar se já existe backup de migração anterior
                    String checkBackup = "SELECT 1 FROM information_schema.columns " +
                                        "WHERE table_name = 'manutencoes' AND column_name = 'foto_comprovante_backup'";
                    var backupExists = jdbcTemplate.queryForList(checkBackup);

                    if (backupExists.isEmpty()) {
                        // 2. Renomear coluna antiga para backup (preserva dados)
                        jdbcTemplate.execute("ALTER TABLE manutencoes RENAME COLUMN foto_comprovante TO foto_comprovante_backup");
                        log.info("  [OK] Coluna antiga renomeada para foto_comprovante_backup");
                    }

                    // 3. Criar nova coluna com tipo correto (se não existir)
                    String checkNew = "SELECT 1 FROM information_schema.columns " +
                                     "WHERE table_name = 'manutencoes' AND column_name = 'foto_comprovante'";
                    if (jdbcTemplate.queryForList(checkNew).isEmpty()) {
                        jdbcTemplate.execute("ALTER TABLE manutencoes ADD COLUMN foto_comprovante BYTEA");
                        log.info("  [OK] Nova coluna foto_comprovante criada com tipo BYTEA");
                    }

                    // 4. Nota: dados antigos ficam em foto_comprovante_backup
                    // Se precisar migrar, fazer manualmente ou via script separado
                    log.info("  [INFO] Dados antigos preservados em foto_comprovante_backup");
                }
            }
        } catch (Exception e) {
            log.info("  [AVISO] Erro ao verificar foto_comprovante: {}", e.getMessage());
        }
    }

    private void addColumnIfNotExists(String table, String column, String type) {
        try {
            String sql = String.format(
                "ALTER TABLE %s ADD COLUMN IF NOT EXISTS %s %s",
                table, column, type
            );
            jdbcTemplate.execute(sql);
        } catch (Exception e) {
            log.info("  [AVISO] Coluna {} já existe ou erro: {}", column, e.getMessage());
        }
    }

    private void migrateGcms() {
        // Dados Funcionais
        addColumnIfNotExists("gcms", "posto", "VARCHAR(30)");
        addColumnIfNotExists("gcms", "situacao", "VARCHAR(30)");
        addColumnIfNotExists("gcms", "data_admissao", "DATE");
        addColumnIfNotExists("gcms", "lotacao", "VARCHAR(255)");

        // Dados Pessoais
        addColumnIfNotExists("gcms", "cpf", "VARCHAR(14)");
        addColumnIfNotExists("gcms", "rg", "VARCHAR(20)");
        addColumnIfNotExists("gcms", "orgao_expedidor", "VARCHAR(20)");
        addColumnIfNotExists("gcms", "data_nascimento", "DATE");
        addColumnIfNotExists("gcms", "telefone", "VARCHAR(20)");
        addColumnIfNotExists("gcms", "email", "VARCHAR(100)");
        addColumnIfNotExists("gcms", "endereco", "VARCHAR(500)");
        addColumnIfNotExists("gcms", "tipo_sanguineo", "VARCHAR(10)");

        // Controle de Armamento
        addColumnIfNotExists("gcms", "possui_porte_arma", "BOOLEAN DEFAULT false");
        addColumnIfNotExists("gcms", "validade_porte", "DATE");
        addColumnIfNotExists("gcms", "arma_modelo", "VARCHAR(255)");
        addColumnIfNotExists("gcms", "arma_calibre", "VARCHAR(255)");
        addColumnIfNotExists("gcms", "arma_numero_serie", "VARCHAR(255)");

        // CNH
        addColumnIfNotExists("gcms", "cnh_categoria", "VARCHAR(5)");
        addColumnIfNotExists("gcms", "cnh_validade", "DATE");

        // Avaliacoes e Treinamentos
        addColumnIfNotExists("gcms", "ultima_avaliacao_psicologica", "DATE");
        addColumnIfNotExists("gcms", "proxima_avaliacao_psicologica", "DATE");
        addColumnIfNotExists("gcms", "ultimo_treinamento_tiro", "DATE");
        addColumnIfNotExists("gcms", "proximo_treinamento_tiro", "DATE");
        addColumnIfNotExists("gcms", "apto_servico_armado", "BOOLEAN DEFAULT false");

        // Contato de Emergencia
        addColumnIfNotExists("gcms", "contato_emergencia_nome", "VARCHAR(100)");
        addColumnIfNotExists("gcms", "contato_emergencia_telefone", "VARCHAR(20)");
        addColumnIfNotExists("gcms", "contato_emergencia_parentesco", "VARCHAR(50)");

        // Observacoes e Foto
        addColumnIfNotExists("gcms", "observacoes", "VARCHAR(1000)");
        addColumnIfNotExists("gcms", "foto_dados", "BYTEA");
        addColumnIfNotExists("gcms", "foto_tipo", "VARCHAR(50)");

        // Atualizar registros existentes com valores padrao
        try {
            jdbcTemplate.update("UPDATE gcms SET posto = 'GCM' WHERE posto IS NULL");
            jdbcTemplate.update("UPDATE gcms SET situacao = 'ATIVO' WHERE situacao IS NULL");
            jdbcTemplate.update("UPDATE gcms SET possui_porte_arma = false WHERE possui_porte_arma IS NULL");
            jdbcTemplate.update("UPDATE gcms SET apto_servico_armado = false WHERE apto_servico_armado IS NULL");
        } catch (Exception e) {
            log.info("  [AVISO] Erro ao atualizar valores padrao GCMs: {}", e.getMessage());
        }

        log.info("  [OK] Tabela gcms atualizada com campos expandidos");
    }

    private void migrateConvocacoes() {
        try {
            // Verificar se tabela existe
            String checkTable = "SELECT 1 FROM information_schema.tables WHERE table_name = 'convocacoes'";
            var exists = jdbcTemplate.queryForList(checkTable);
            if (exists.isEmpty()) {
                log.info("  [INFO] Tabela convocacoes ainda nao existe, sera criada pelo Hibernate");
                return;
            }

            // Corrigir coluna nome se estiver como bytea
            fixColumnType("convocacoes", "nome", "VARCHAR(100)");
            fixColumnType("convocacoes", "descricao", "VARCHAR(500)");
            fixColumnType("convocacoes", "local", "VARCHAR(200)");

            log.info("  [OK] Tabela convocacoes verificada");
        } catch (Exception e) {
            log.info("  [AVISO] Erro ao migrar convocacoes: {}", e.getMessage());
        }
    }

    private void fixColumnType(String table, String column, String targetType) {
        try {
            String checkSql = "SELECT data_type FROM information_schema.columns " +
                             "WHERE table_name = ? AND column_name = ?";
            var results = jdbcTemplate.queryForList(checkSql, table, column);

            if (!results.isEmpty()) {
                String dataType = (String) results.get(0).get("data_type");
                if ("bytea".equals(dataType)) {
                    log.warn("  [ATENCAO] Coluna {}.{} esta como bytea, convertendo para {}", table, column, targetType);
                    // Converter bytea para varchar usando decode
                    String alterSql = String.format(
                        "ALTER TABLE %s ALTER COLUMN %s TYPE %s USING convert_from(%s, 'UTF8')",
                        table, column, targetType, column
                    );
                    jdbcTemplate.execute(alterSql);
                    log.info("  [OK] Coluna {}.{} convertida para {}", table, column, targetType);
                }
            }
        } catch (Exception e) {
            log.info("  [AVISO] Erro ao corrigir tipo da coluna {}.{}: {}", table, column, e.getMessage());
        }
    }

    private void migrateNaturezasAcentos() {
        try {
            // ========== CORRIGIR NOMES DOS GRUPOS ==========
            // Grupo A - Crimes Contra a Pessoa
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Crimes Contra a Pessoa' WHERE codigo = 'A' AND nome != 'Crimes Contra a Pessoa'");

            // Grupo B - Crimes Contra o Patrimônio
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Crimes Contra o Patrimônio' WHERE codigo = 'B' AND nome != 'Crimes Contra o Patrimônio'");

            // Grupo C - Trânsito
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Trânsito' WHERE codigo = 'C' AND nome != 'Trânsito'");

            // Grupo D - Drogas e Entorpecentes
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Drogas e Entorpecentes' WHERE codigo = 'D' AND nome != 'Drogas e Entorpecentes'");

            // Grupo E - Violência Doméstica
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Violência Doméstica' WHERE codigo = 'E' AND nome != 'Violência Doméstica'");

            // Grupo F - Meio Ambiente
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Meio Ambiente' WHERE codigo = 'F' AND nome != 'Meio Ambiente'");

            // Grupo G - Perturbação e Ordem Pública
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Perturbação e Ordem Pública' WHERE codigo = 'G' AND nome != 'Perturbação e Ordem Pública'");

            // Grupo H - Assistencial
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Assistencial' WHERE codigo = 'H' AND nome != 'Assistencial'");

            // Grupo I - Averiguação
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Averiguação' WHERE codigo = 'I' AND nome != 'Averiguação'");

            // Grupo J - Saúde
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Saúde' WHERE codigo = 'J' AND nome != 'Saúde'");

            // Grupo K - Apoio a Órgãos Públicos
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Apoio a Órgãos Públicos' WHERE codigo = 'K' AND nome != 'Apoio a Órgãos Públicos'");

            // Grupo L - Segurança Patrimonial
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Segurança Patrimonial' WHERE codigo = 'L' AND nome != 'Segurança Patrimonial'");

            // Grupo M - Ações Comunitárias
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Ações Comunitárias' WHERE codigo = 'M' AND nome != 'Ações Comunitárias'");

            // Grupo N - Defesa Civil
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Defesa Civil' WHERE codigo = 'N' AND nome != 'Defesa Civil'");

            // Grupo O - Fiscalização
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Fiscalização' WHERE codigo = 'O' AND nome != 'Fiscalização'");

            // Grupo Z - Outros
            jdbcTemplate.update("UPDATE grupos_natureza SET nome = 'Outros' WHERE codigo = 'Z' AND nome != 'Outros'");

            log.info("  [OK] Grupos de natureza atualizados com acentos");

            // ========== CORRIGIR NOMES DAS NATUREZAS ==========

            // Grupo A - Crimes Contra a Pessoa
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Homicídio Doloso' WHERE codigo = 'A01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Homicídio Culposo' WHERE codigo = 'A02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Tentativa de Homicídio' WHERE codigo = 'A03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Lesão Corporal Dolosa' WHERE codigo = 'A04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Lesão Corporal Culposa' WHERE codigo = 'A05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Ameaça' WHERE codigo = 'A06'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Sequestro/Cárcere Privado' WHERE codigo = 'A07'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Maus Tratos' WHERE codigo = 'A08'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Estupro' WHERE codigo = 'A09'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Importunação Sexual' WHERE codigo = 'A10'");

            // Grupo B - Crimes Contra o Patrimônio
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Furto Simples' WHERE codigo = 'B01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Furto Qualificado' WHERE codigo = 'B02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Furto de Veículo' WHERE codigo = 'B03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Roubo' WHERE codigo = 'B04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Roubo de Veículo' WHERE codigo = 'B05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Latrocínio' WHERE codigo = 'B06'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Estelionato' WHERE codigo = 'B07'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Dano/Vandalismo' WHERE codigo = 'B08'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Receptação' WHERE codigo = 'B09'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apropriação Indébita' WHERE codigo = 'B10'");

            // Grupo C - Trânsito
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Acidente sem Vítima' WHERE codigo = 'C01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Acidente com Vítima' WHERE codigo = 'C02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Acidente com Vítima Fatal' WHERE codigo = 'C03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Atropelamento' WHERE codigo = 'C04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Direção sob Influência de Álcool' WHERE codigo = 'C05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Direção sem Habilitação' WHERE codigo = 'C06'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Veículo Abandonado' WHERE codigo = 'C07'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Infração de Trânsito' WHERE codigo = 'C08'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Fuga de Local de Acidente' WHERE codigo = 'C09'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Bloqueio/Fiscalização' WHERE codigo = 'C10'");

            // Grupo D - Drogas e Entorpecentes
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Porte de Drogas para Uso' WHERE codigo = 'D01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Tráfico de Drogas' WHERE codigo = 'D02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Associação para o Tráfico' WHERE codigo = 'D03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apreensão de Drogas' WHERE codigo = 'D04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Denúncia de Tráfico' WHERE codigo = 'D05'");

            // Grupo E - Violência Doméstica
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Lesão Corporal (Maria da Penha)' WHERE codigo = 'E01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Ameaça (Maria da Penha)' WHERE codigo = 'E02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Descumprimento de Medida Protetiva' WHERE codigo = 'E03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Violência Psicológica' WHERE codigo = 'E04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Cárcere Privado (Maria da Penha)' WHERE codigo = 'E05'");

            // Grupo F - Meio Ambiente
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Desmatamento Ilegal' WHERE codigo = 'F01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Queimada Ilegal' WHERE codigo = 'F02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Poluição Ambiental' WHERE codigo = 'F03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Maus Tratos a Animais' WHERE codigo = 'F04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Caça/Pesca Ilegal' WHERE codigo = 'F05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Abandono de Animais' WHERE codigo = 'F06'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Resgate de Animais' WHERE codigo = 'F07'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Descarte Irregular de Lixo' WHERE codigo = 'F08'");

            // Grupo G - Perturbação e Ordem Pública
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Perturbação do Sossego' WHERE codigo = 'G01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Som Alto/Poluição Sonora' WHERE codigo = 'G02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Aglomeração/Festa Irregular' WHERE codigo = 'G03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Vias de Fato' WHERE codigo = 'G04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Desordem/Tumulto' WHERE codigo = 'G05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Desacato' WHERE codigo = 'G06'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Resistência' WHERE codigo = 'G07'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Desobediência' WHERE codigo = 'G08'");

            // Grupo H - Assistencial
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Auxílio à População' WHERE codigo = 'H01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Pessoa Perdida/Desaparecida' WHERE codigo = 'H02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Pessoa em Situação de Rua' WHERE codigo = 'H03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Condução de Pessoas' WHERE codigo = 'H04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Atendimento Social' WHERE codigo = 'H05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Localização de Pessoa' WHERE codigo = 'H06'");

            // Grupo I - Averiguação
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Averiguação de Pessoa Suspeita' WHERE codigo = 'I01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Averiguação de Veículo Suspeito' WHERE codigo = 'I02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Averiguação de Local Suspeito' WHERE codigo = 'I03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Denúncia Anônima' WHERE codigo = 'I04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Ronda Preventiva' WHERE codigo = 'I05'");

            // Grupo J - Saúde
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Emergência Médica' WHERE codigo = 'J01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Surto Psiquiátrico' WHERE codigo = 'J02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Tentativa de Suicídio' WHERE codigo = 'J03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio ao SAMU' WHERE codigo = 'J04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Óbito Natural' WHERE codigo = 'J05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Óbito a Esclarecer' WHERE codigo = 'J06'");

            // Grupo K - Apoio a Órgãos Públicos
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio à Polícia Militar' WHERE codigo = 'K01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio à Polícia Civil' WHERE codigo = 'K02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio ao Corpo de Bombeiros' WHERE codigo = 'K03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio à Vigilância Sanitária' WHERE codigo = 'K04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio ao Conselho Tutelar' WHERE codigo = 'K05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio ao Oficial de Justiça' WHERE codigo = 'K06'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio à Prefeitura/Secretarias' WHERE codigo = 'K07'");

            // Grupo L - Segurança Patrimonial
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Ronda em Próprio Municipal' WHERE codigo = 'L01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Alarme Disparado' WHERE codigo = 'L02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Invasão de Próprio Municipal' WHERE codigo = 'L03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Vigilância de Evento' WHERE codigo = 'L04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Escolta de Valores' WHERE codigo = 'L05'");

            // Grupo M - Ações Comunitárias
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Palestra Educativa' WHERE codigo = 'M01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Ronda Escolar' WHERE codigo = 'M02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Ação Comunitária' WHERE codigo = 'M03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Visita Comunitária' WHERE codigo = 'M04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Patrulha Maria da Penha' WHERE codigo = 'M05'");

            // Grupo N - Defesa Civil
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Alagamento/Inundação' WHERE codigo = 'N01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Queda de Árvore' WHERE codigo = 'N02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Deslizamento de Terra' WHERE codigo = 'N03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Incêndio' WHERE codigo = 'N04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Risco de Desabamento' WHERE codigo = 'N05'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apoio em Desastre' WHERE codigo = 'N06'");

            // Grupo O - Fiscalização
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Comércio Irregular' WHERE codigo = 'O01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Ocupação Irregular' WHERE codigo = 'O02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Fiscalização de Posturas' WHERE codigo = 'O03'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Apreensão de Mercadorias' WHERE codigo = 'O04'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Notificação/Advertência' WHERE codigo = 'O05'");

            // Grupo Z - Outros
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Outros (Especificar)' WHERE codigo = 'Z01'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Informação/Orientação' WHERE codigo = 'Z02'");
            jdbcTemplate.update("UPDATE naturezas SET nome = 'Encaminhamento' WHERE codigo = 'Z03'");

            log.info("  [OK] Naturezas atualizadas com acentos corretos");
        } catch (Exception e) {
            log.info("  [AVISO] Erro ao migrar acentos: {}", e.getMessage());
        }
    }
}
