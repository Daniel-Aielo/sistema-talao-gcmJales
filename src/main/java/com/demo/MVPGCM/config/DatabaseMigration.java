package com.demo.MVPGCM.config;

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
@Component
@Order(1)
public class DatabaseMigration implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("=== Executando migrações de banco de dados ===");

        migrateUsuarios();  // DEVE SER PRIMEIRO - corrige enums antes de carregar entidades
        migrateNaturezas();
        migrateManutencoes();
        migrateGcms();
        migrateBancoHoras();

        System.out.println("=== Migrações concluídas ===");
    }

    private void migrateUsuarios() {
        // Converter perfil OPERADOR para AGENTE (OPERADOR foi removido do enum)
        try {
            int updated = jdbcTemplate.update("UPDATE usuarios SET perfil = 'AGENTE' WHERE perfil = 'OPERADOR'");
            if (updated > 0) {
                System.out.println("  [OK] " + updated + " usuario(s) com perfil OPERADOR convertido(s) para AGENTE");
            }
        } catch (Exception e) {
            System.out.println("  [AVISO] Erro ao migrar perfis: " + e.getMessage());
        }
        System.out.println("  [OK] Tabela usuarios verificada");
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
            System.out.println("  [AVISO] Erro ao atualizar nome: " + e.getMessage());
        }

        System.out.println("  [OK] Tabela naturezas atualizada");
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

        System.out.println("  [OK] Tabela manutencoes atualizada");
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
                System.out.println("  [OK] Coluna foto_comprovante criada");
            } else {
                String dataType = (String) results.get(0).get("data_type");
                if (!"bytea".equals(dataType)) {
                    // Tipo errado, dropar e recriar
                    jdbcTemplate.execute("ALTER TABLE manutencoes DROP COLUMN foto_comprovante");
                    jdbcTemplate.execute("ALTER TABLE manutencoes ADD COLUMN foto_comprovante BYTEA");
                    System.out.println("  [OK] Coluna foto_comprovante recriada com tipo BYTEA");
                }
            }
        } catch (Exception e) {
            System.out.println("  [AVISO] Erro ao verificar foto_comprovante: " + e.getMessage());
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
            System.out.println("  [AVISO] Coluna " + column + " já existe ou erro: " + e.getMessage());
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
            System.out.println("  [AVISO] Erro ao atualizar valores padrao GCMs: " + e.getMessage());
        }

        System.out.println("  [OK] Tabela gcms atualizada com campos expandidos");
    }

    private void migrateBancoHoras() {
        try {
            // Adicionar coluna gera_debito com default true
            addColumnIfNotExists("banco_horas", "gera_debito", "BOOLEAN DEFAULT true");

            // Atualizar registros existentes que tem NULL
            jdbcTemplate.update("UPDATE banco_horas SET gera_debito = true WHERE gera_debito IS NULL");

            // Adicionar coluna para ocorrencia de origem
            addColumnIfNotExists("banco_horas", "ocorrencia_origem_id", "BIGINT");

            // Criar indice para consultas por ocorrencia
            try {
                jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_banco_horas_ocorrencia ON banco_horas(ocorrencia_origem_id)");
            } catch (Exception e) {
                // Index may already exist
            }

            // Criar indice para consultas por gera_debito
            try {
                jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_banco_horas_gera_debito ON banco_horas(gera_debito)");
            } catch (Exception e) {
                // Index may already exist
            }

            System.out.println("  [OK] Tabela banco_horas atualizada para suporte a ocorrencias");
        } catch (Exception e) {
            System.out.println("  [AVISO] Erro ao migrar banco_horas: " + e.getMessage());
        }
    }
}
