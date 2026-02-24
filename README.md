# Control GCM - Sistema de Gestao da Guarda Civil Municipal

Sistema web completo para gestao operacional da Guarda Civil Municipal de Jales - SP.

## Visao Geral

O **Control GCM** centraliza todas as operacoes da corporacao:

- Registro e controle de ocorrencias (taloes)
- Gestao completa da frota de viaturas
- Controle de manutencoes e abastecimentos
- Cadastro e gestao do efetivo (GCMs)
- Escalas de servico e turnos
- Trocas de plantao entre GCMs
- Checklists operacionais
- Controle de equipamentos
- Alertas e notificacoes automaticas
- Relatorios gerenciais e dashboards

## Tecnologias

| Componente | Tecnologia | Versao |
|------------|------------|--------|
| **Backend** | Spring Boot | 3.3.7 |
| **Linguagem** | Java | 17 |
| **Frontend** | Thymeleaf + Bootstrap 5 | - |
| **Interatividade** | HTMX | 3.5.1 |
| **Graficos** | Chart.js | 4.4.1 |
| **Banco de Dados** | PostgreSQL | 15+ |
| **Banco de Testes** | H2 | - |
| **Autenticacao** | Spring Security 6 | - |
| **Cache** | Caffeine | - |
| **Relatorios Excel** | Apache POI | 5.2.5 |
| **Relatorios PDF** | OpenPDF | 1.3.35 |
| **Documentacao API** | Swagger/OpenAPI | 2.3.0 |

## Requisitos

- Java 17+
- PostgreSQL 15+
- Maven 3.9+
- Tomcat 10.1+ (para deploy em producao)

## Instalacao

### 1. Clonar o repositorio
```bash
git clone <url-do-repositorio>
cd MVPGCM
```

### 2. Criar banco de dados
```sql
CREATE DATABASE gcm_jales;
```

### 3. Configurar variaveis de ambiente

Copie o arquivo de exemplo e configure:
```bash
cp .env.example .env
```

Edite o arquivo `.env`:
```properties
DB_URL=jdbc:postgresql://localhost:5432/gcm_jales
DB_USERNAME=postgres
DB_PASSWORD=sua_senha
```

### 4. Executar o projeto

**Desenvolvimento:**
```bash
mvn spring-boot:run
```

**Producao (WAR):**
```bash
mvn clean package
# Deploy controlgcm.war no Tomcat
```

### 5. Acessar
- Aplicacao: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html

## Credenciais Padrao

| Usuario | Senha | Perfil |
|---------|-------|--------|
| admin | admin123 | ADMIN |
| operador | operador123 | OPERADOR |

## Modulos do Sistema

### Gestao de Taloes (Ocorrencias)
- Abertura com geracao automatica de numero
- Registro de guarnicao, envolvidos e anexos
- Geolocalizacao opcional
- Fechamento com classificacao e resultado
- Vinculos entre taloes relacionados
- Templates para agilizar abertura
- Exportacao PDF/Excel

### Gestao de Efetivo
- Cadastro completo de GCMs (dados pessoais, funcionais, armamento, CNH)
- Controle de situacao funcional (ativo, ferias, licenca, etc.)
- Historico de alteracoes de situacao
- Alertas de vencimentos (porte de arma, CNH, avaliacoes)
- Foto do agente

### Escalas de Servico
- Criacao por turno e periodo (mes/ano)
- Status: Rascunho, Publicada, Arquivada
- Tipos de escala: Servico, Folga, Ferias, Licenca, etc.
- Validacao de minimo de agentes
- Impressao formatada

### Trocas de Plantao
- Workflow completo: Solicitante -> Substituto -> Supervisor
- Acompanhamento de status
- Atualizacao automatica da escala

### Gestao de Frota
- Cadastro de viaturas (prefixo, placa, modelo, etc.)
- Controle de quilometragem
- Alertas de licenciamento, seguro e manutencao
- Abastecimentos com calculo de consumo
- Manutencoes preventivas e corretivas
- Checklists de inspecao
- Equipamentos instalados

### Alertas Automaticos
- Documentos vencidos (licenciamento, seguro, CNH, porte)
- Manutencoes pendentes
- Equipamentos vencidos
- Escalas nao publicadas

### Relatorios
- Dashboard com estatisticas em tempo real
- Graficos interativos (Chart.js)
- Exportacao Excel e PDF
- Relatorios diarios

## Estrutura do Projeto

```
src/main/java/com/demo/MVPGCM/
├── config/          # Configuracoes (Security, Cache, Audit, etc.)
├── controller/      # Controllers MVC (25 controllers)
├── dto/             # Data Transfer Objects
├── exception/       # Excecoes customizadas
├── model/           # Entidades JPA (43 modelos)
├── repository/      # Repositorios JPA (23 repositories)
└── service/         # Logica de negocio (24 services)

src/main/resources/
├── templates/       # Templates Thymeleaf (65+ paginas)
├── static/css/      # Estilos CSS
├── db/              # Scripts de migracao
└── application.properties
```

## Perfis de Usuario

| Perfil | Nivel | Descricao |
|--------|-------|-----------|
| **ADMIN** | 100 | Acesso total ao sistema |
| **COMANDANTE** | 90 | Acesso operacional completo |
| **SUBCOMANDANTE** | 80 | Acesso operacional |
| **CORREGEDOR** | 70 | Acesso a corregedoria e efetivo |
| **INSPETOR** | 60 | Acesso ao setor/turno |
| **AGENTE** | 50 | Abertura/fechamento de taloes |

## Seguranca

- Autenticacao com Spring Security
- Senhas criptografadas (BCrypt)
- Protecao CSRF
- Headers de seguranca (X-Frame-Options, CSP)
- Controle de acesso por perfil
- Auditoria automatica (createdBy, updatedBy)

## API

Documentacao completa disponivel em `/swagger-ui.html`

### Principais Endpoints

- `/talao` - Gestao de taloes
- `/efetivo/agentes` - Gestao de GCMs
- `/efetivo/escalas` - Escalas de servico
- `/efetivo/turnos` - Turnos de trabalho
- `/efetivo/trocas` - Trocas de plantao
- `/cadastros/viaturas` - Viaturas
- `/cadastros/naturezas` - Naturezas de ocorrencia
- `/abastecimentos` - Abastecimentos
- `/manutencoes` - Manutencoes
- `/gestao/*` - Dashboards de gestao
- `/alertas` - Central de alertas

## Contribuicao

Este projeto e de uso interno da Guarda Civil Municipal de Jales - SP.

## Licenca

Uso restrito - GCM Jales

---

**Control GCM v2.0** - Sistema de Gestao da Guarda Civil Municipal de Jales
