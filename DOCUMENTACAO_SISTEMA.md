# Control GCM - Sistema de Gestao da Guarda Civil Municipal

## Visao Geral

O **Control GCM** e um sistema web completo de gestao desenvolvido para a Guarda Civil Municipal de Jales - SP. O sistema centraliza todas as operacoes da corporacao, oferecendo:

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
- Gestao Operacional integrada

### Tecnologias Utilizadas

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
| **Mapeamento** | Leaflet + OpenStreetMap | - |

---

## Arquitetura do Sistema

### Estrutura de Pacotes

```
src/main/java/com/demo/MVPGCM/
├── MvpgcmApplication.java          # Classe principal
├── config/                         # Configuracoes (9 classes)
│   ├── AuditConfig.java           # Auditoria JPA
│   ├── CacheConfig.java           # Cache Caffeine
│   ├── CustomAuthenticationHandler.java # Handler de autenticacao
│   ├── DatabaseMigration.java     # Migracoes
│   ├── DataInitializer.java       # Dados iniciais
│   ├── GlobalExceptionHandler.java # Tratamento de excecoes
│   ├── NaturezaDataInitializer.java # Naturezas iniciais
│   ├── SecurityConfig.java        # Spring Security
│   ├── SwaggerConfig.java         # OpenAPI
│   ├── TimezoneConfig.java        # Configuracao de timezone
│   └── WebConfig.java             # Configuracao Web
├── controller/                     # Controllers MVC (30 classes)
├── dto/                           # Data Transfer Objects (9 classes)
├── exception/                     # Excecoes customizadas (4 classes)
├── model/                         # Entidades JPA (69 classes)
├── repository/                    # Repositorios JPA (27 interfaces)
├── service/                       # Logica de negocio (33 classes)
├── util/                          # Classes utilitarias (1 classe)
│   └── DiaUtilUtil.java          # Calculos de dias uteis
└── validation/                    # Validadores customizados

src/main/resources/
├── application.properties         # Configuracoes
├── application-prod.properties    # Configuracoes producao
├── data.sql                       # SQL de inicializacao
├── db/                           # Scripts de migracao
├── static/
│   ├── css/                      # Estilos (15+ arquivos)
│   │   ├── style.css            # Estilos globais
│   │   ├── components/          # Componentes CSS
│   │   ├── layout/              # Layout CSS
│   │   └── pages/               # Paginas especificas
│   ├── js/                      # JavaScript
│   │   ├── app.js               # Entry point
│   │   └── core/                # Modulos core
│   └── manifest.json             # PWA Manifest
└── templates/                     # Templates Thymeleaf (95+ HTML)
    ├── corregedoria/             # Modulo corregedoria
    │   ├── auditoria/           # Auditoria
    │   ├── denuncias/           # Denuncias
    │   ├── pads/                # PADs
    │   ├── penalidades/         # Penalidades
    │   └── sindicancias/        # Sindicancias
    ├── efetivo/                  # Modulo efetivo
    │   ├── agentes/             # GCMs
    │   ├── banco-horas/         # Banco de horas
    │   ├── escalas/             # Escalas (+ ocorrencias, historico)
    │   ├── trocas/              # Trocas de plantao
    │   └── turnos/              # Turnos
    ├── monitoramento/            # Monitoramento
    │   └── clima.html           # Painel de clima
    ├── notificacoes/             # Notificacoes
    └── talao/                    # Taloes (+ mapa de calor)
```

---

## Modulos do Sistema

### 1. Autenticacao e Usuarios

#### 1.1 Login
- Acesso ao sistema mediante login e senha
- Sessao segura com Spring Security
- Protecao CSRF
- Headers de seguranca (X-Frame-Options, CSP, etc.)
- Tela de login responsiva

#### 1.2 Perfis de Usuario

| Perfil | Nivel | Descricao |
|--------|-------|-----------|
| **ADMIN** | 100 | Acesso total ao sistema, gerenciamento de usuarios |
| **COMANDANTE** | 90 | Acesso operacional completo |
| **SUBCOMANDANTE** | 80 | Acesso operacional |
| **CORREGEDOR** | 70 | Acesso a corregedoria e efetivo |
| **INSPETOR** | 60 | Acesso ao setor/turno |
| **AGENTE** | 50 | Abertura/fechamento de taloes |

**Metodos de verificacao:**
- `temNivelMinimo(Perfil)`: Verificacao de hierarquia
- `podeAcessarEfetivo()`: ADMIN, COMANDANTE, SUBCOMANDANTE, CORREGEDOR
- `podeAcessarCorregedoria()`: ADMIN, CORREGEDOR

#### 1.3 Cadastro de Usuarios
- Nome completo (3-100 caracteres)
- Login (unico, 3-50 caracteres, alphanumeric)
- Senha (criptografada com BCrypt, min 6 caracteres)
- Perfil (6 opcoes)
- Status ativo/inativo
- Vinculo opcional com GCM

---

### 2. Dashboard e Gestao Operacional

O dashboard e a pagina inicial do sistema e apresenta:

#### 2.1 Estatisticas em Tempo Real
- **Taloes Abertos:** Quantidade de ocorrencias em andamento
- **Total Hoje:** Taloes abertos no dia
- **Total Semana:** Taloes da semana atual
- **Total Mes:** Taloes do mes atual
- **Total Geral:** Todos os taloes do sistema

#### 2.2 Rankings do Mes
- **Top Naturezas:** Tipos de ocorrencia mais frequentes
- **Top Viaturas:** Viaturas mais utilizadas
- **Top GCMs:** Guardas com mais atendimentos

#### 2.3 Graficos Interativos (Chart.js)
- Atendimentos dos ultimos 7 dias
- Distribuicao por dia da semana
- Graficos por turno
- Distribuicao por natureza

#### 2.4 Dashboards Especializados
- `/gestao/taloes` - Dashboard de ocorrencias
- `/gestao/frota` - Dashboard de viaturas e manutencoes
- `/gestao/efetivo` - Dashboard do efetivo

---

### 3. Gestao de Taloes (Ocorrencias)

O modulo principal do sistema para registro e controle de ocorrencias.

#### 3.1 Abertura de Talao

**Campos obrigatorios:**
- **Numero:** Gerado automaticamente (formato: TAL-YYYYMMDD-XXX)
- **Data/Hora Abertura:** Automatico
- **Natureza:** Tipo da ocorrencia (FK)
- **Local:** Endereco/descricao do local (3-500 caracteres)
- **KM Inicial:** Quilometragem da viatura (0-9999999)
- **Viatura:** Selecao da viatura utilizada (FK)
- **GCM Solicitante:** Guarda responsavel (FK)
- **Operador:** Usuario que registrou (automatico)

**Campos opcionais:**
- **Geolocalizacao:** Latitude (-90 a 90) e longitude (-180 a 180)
- **Observacoes:** Ate 2000 caracteres
- **Narrativa:** Relato detalhado (ate 5000 caracteres)
- **Encaminhamento:** Destino (ate 200 caracteres)

#### 3.2 Guarnicao
Registro dos GCMs que participaram da ocorrencia:
- Matricula e nome do GCM
- Funcao: Motorista, Patrulheiro, Comandante da Guarnicao, etc.

#### 3.3 Envolvidos
Cadastro de pessoas relacionadas a ocorrencia:

| Tipo | Descricao |
|------|-----------|
| VITIMA | Pessoa que sofreu a ocorrencia |
| ACUSADO | Responsavel pela ocorrencia |
| TESTEMUNHA | Quem presenciou os fatos |
| RELATOR | Quem relatou a ocorrencia |
| CONDUTOR | Motorista envolvido |
| OUTRO | Demais envolvidos |

**Dados do envolvido:**
- Nome (obrigatorio)
- RG, CPF
- Telefone, Endereco
- Observacao

#### 3.4 Anexos
Upload de arquivos relacionados a ocorrencia:
- Imagens (JPG, PNG, etc.)
- Documentos (PDF)
- Limite: 10MB por arquivo
- Armazenamento: BYTEA no PostgreSQL
- Visualizacao inline para imagens

#### 3.5 Vinculos entre Taloes

| Tipo | Descricao |
|------|-----------|
| DESDOBRAMENTO | Ocorrencia derivada |
| CONTINUACAO | Talao da continuidade a outro |
| RELACIONADO | Taloes com relacao |

#### 3.6 Classificacao e Resultado

**Classificacao do Talao (ClassificacaoTalao):**
| Classificacao | Descricao |
|---------------|-----------|
| PENDENTE | Aguardando providencias ou desdobramentos |
| RESOLVIDO | Ocorrencia resolvida no local |
| ENCAMINHADO | Encaminhado para outro orgao |
| ARQUIVADO | Arquivado sem providencias adicionais |
| TRANSFERIDO | Transferido para outra unidade/turno |

**Tipos de Resultado (TipoResultado):**
| Resultado | Descricao |
|-----------|-----------|
| ORIENTACAO | Orientacao verbal as partes |
| ENCAMINHAMENTO_DP | Delegacia de Policia |
| ENCAMINHAMENTO_HOSPITAL | Unidade de saude |
| ENCAMINHAMENTO_CRAS | CRAS/Assistencia Social |
| ENCAMINHAMENTO_CONSELHO | Conselho Tutelar |
| TERMO_CIRCUNSTANCIADO | Lavratura de TC |
| APREENSAO | Apreensao de materiais/objetos |
| CONDUCAO | Conducao de envolvido |
| FLAGRANTE | Prisao em flagrante |
| ADVERTENCIA | Advertencia verbal ou escrita |
| NOTIFICACAO | Notificacao ou auto de infracao |
| MEDIACAO | Mediacao de conflito |
| PATRULHAMENTO | Patrulhamento preventivo |
| APOIO | Apoio a outros orgaos |
| SEM_RESULTADO | Nenhuma acao especifica |
| OUTRO | Outro tipo nao listado |

#### 3.7 Fechamento de Talao
- **KM Final:** Quilometragem ao encerrar (obrigatorio)
- **Observacoes:** Notas finais
- **Classificacao:** Situacao final
- **Resultado:** Acao principal realizada
- Validacao: KM Final >= KM Inicial
- Calculo automatico de KM rodados
- Registro de data/hora fechamento

#### 3.8 Status do Talao
| Status | Descricao |
|--------|-----------|
| ABERTO | Talao em andamento, pode ser editado |
| FECHADO | Talao finalizado |

#### 3.9 Templates de Talao
Templates pre-configurados para agilizar a abertura:
- Nome do template
- Natureza padrao
- Viatura padrao
- GCM padrao
- Local padrao

#### 3.10 Historico de Alteracoes
- Registro automatico via JPA Auditing
- Campos: createdAt, updatedAt, createdBy, updatedBy

---

### 4. Cadastro de Naturezas

Tipos de ocorrencia organizados por grupo.

#### 4.1 Grupos de Natureza (GrupoNatureza)
Cada grupo possui:
- Codigo (1 caractere, unico)
- Nome
- Cor do texto (hex)
- Cor de fundo (hex)
- Status ativo/inativo
- Lista de naturezas (OneToMany)

#### 4.2 Naturezas
- Codigo (4 digitos, unico, padrao X000)
- Nome (3-200 caracteres)
- Descricao
- Grupo associado (FK)
- Status ativo/inativo

**Metodos uteis:**
- `getCodigoNome()`: Formato "X000 - Nome"
- `getCorTexto()`, `getCorFundo()`: Cores do grupo

---

### 5. Gestao de GCMs (Efetivo)

#### 5.1 Dados Cadastrais

**Dados Funcionais:**
- Matricula (unica)
- Nome completo
- Posto/Graduacao (PostoGcm)
- Situacao funcional (SituacaoGcm)
- Data de admissao
- Lotacao
- Status ativo/inativo

**Dados Pessoais:**
- CPF, RG
- Data de nascimento
- Telefone, Email
- Endereco completo
- Foto (BYTEA)

**Armamento:**
- Possui porte de arma
- Validade do porte
- Modelo e calibre da arma
- Apto para servico armado

**CNH:**
- Categoria da CNH
- Validade da CNH

**Capacitacoes:**
- Ultima avaliacao psicologica
- Proximo treinamento de tiro

**Contato de Emergencia:**
- Nome do contato
- Telefone do contato

#### 5.2 Postos/Graduacoes (PostoGcm)

| Posto | Abreviacao | Nivel |
|-------|------------|-------|
| GCM | GCM | 1 |
| GCM Classe A | GCM-A | 2 |
| GCM Classe B | GCM-B | 3 |
| GCM Classe C | GCM-C | 4 |
| Inspetor | Insp. | 5 |
| Inspetor Classe A | Insp.A | 6 |
| Inspetor Classe B | Insp.B | 7 |
| Subcomandante | Sub-Cmd | 8 |
| Comandante | Cmd | 9 |

**Metodos uteis:**
- `isGraduado()`: Verifica se e inspetor ou superior

#### 5.3 Situacao Funcional (SituacaoGcm)

| Situacao | Descricao | Badge |
|----------|-----------|-------|
| ATIVO | Disponivel para escala | success |
| FERIAS | Em periodo de ferias | info |
| LICENCA_MEDICA | Afastamento medico | warning |
| LICENCA_PREMIO | Licenca premio | info |
| AFASTADO | Afastamento administrativo | secondary |
| SUSPENSO | Suspensao disciplinar | danger |
| CEDIDO | Cedido a outro orgao | secondary |
| DEMITIDO | Desligado da corporacao | dark |
| APOSENTADO | Inativo por aposentadoria | dark |

**Metodos uteis:**
- `isDisponivel()`: Verifica se pode ser escalado

#### 5.4 Alertas Automaticos do GCM
O sistema gera alertas quando:
- Porte de arma vencido ou proximo de vencer (30 dias)
- CNH vencida ou proxima de vencer (30 dias)
- Avaliacao psicologica vencida ou proxima
- Treinamento de tiro vencido ou proximo

**Metodos de verificacao:**
- `isPorteVencido()`, `isPorteProximoVencer()`
- `isCnhVencida()`, `isCnhProximaVencer()`
- `temAlerta()`, `contarAlertas()`
- `isPodeSerMotorista()`

#### 5.5 Historico de Situacao (GcmHistoricoSituacao)
- Rastreamento de mudancas de situacao
- Data de inicio e fim de cada situacao
- Motivo/justificativa
- Observacoes

---

### 6. Gestao de Viaturas

#### 6.1 Dados Cadastrais
- Prefixo (identificacao interna, ex: P-001)
- Placa (validacao regex)
- Modelo, Marca, Cor
- Ano de fabricacao e modelo
- Chassi, RENAVAM
- Status ativo/inativo

#### 6.2 Status da Viatura (StatusViatura)

| Status | Descricao |
|--------|-----------|
| OPERACIONAL | Disponivel para uso |
| MANUTENCAO | Em reparo |
| INOPERANTE | Fora de operacao |
| RESERVA | Viatura reserva |

#### 6.3 Controle de Quilometragem
- KM atual
- KM proxima troca de oleo
- KM proxima revisao

#### 6.4 Vencimentos
- Licenciamento
- Seguro
- Data proxima revisao

#### 6.5 Alertas Automaticos da Viatura
O sistema gera alertas quando:
- Licenciamento vencido ou proximo de vencer (30 dias)
- Seguro vencido ou proximo de vencer (30 dias)
- Necessidade de troca de oleo (por KM)
- Necessidade de revisao (por KM ou data)

**Metodos de verificacao:**
- `isLicenciamentoVencido()`, `isLicenciamentoProximoVencer()`
- `isSeguroVencido()`, `isSeguroProximoVencer()`
- `isPrecisaTrocaOleo()`, `isPrecisaRevisao()`
- `temAlerta()`, `getContadorAlertas()`
- `getKmParaTrocaOleo()`, `getKmParaRevisao()`

---

### 7. Turnos

#### 7.1 Cadastro de Turnos
- Nome (ex: "Alfa", "Bravo", "Charlie")
- Descricao
- Horario de inicio e fim (LocalTime)
- Regime de trabalho (RegimeTurno)
- Setor (Operacional, ROMU, etc.)
- Minimo de agentes
- Cor para visualizacao (hex)
- Status ativo/inativo

#### 7.2 Regimes de Turno (RegimeTurno)

| Regime | Descricao | Ciclo |
|--------|-----------|-------|
| REGIME_12X36 | Trabalha 12h, folga 36h | 1 dia servico + 1 dia folga |
| REGIME_24X72 | Trabalha 24h, folga 72h | 1 dia servico + 3 dias folga |
| ADMINISTRATIVO | Horario comercial | 5 dias servico + 2 dias folga |
| PLANTAO | Escala especial | Variavel |

**Metodos uteis:**
- `getHorarioFormatado()`: "06:00 - 18:00"
- `getDuracaoFormatada()`: "12h"
- `isNoturno()`: Verifica se passa da meia-noite

---

### 8. Escalas de Servico

#### 8.1 Cadastro de Escalas
- Mes/Ano de referencia
- Turno associado (FK)
- Status da escala (StatusEscala)
- Observacoes
- Usuario que criou (FK)
- Usuario que publicou (FK)
- Datas de criacao e publicacao

#### 8.2 Status da Escala (StatusEscala)

| Status | Descricao |
|--------|-----------|
| RASCUNHO | Em elaboracao, pode ser editada |
| PUBLICADA | Vigente, bloqueada para edicao |
| ARQUIVADA | Mes concluido |

#### 8.3 Itens da Escala (EscalaItem)
Cada GCM tem um tipo para cada dia:

| Tipo | Sigla | Cor | Descricao |
|------|-------|-----|-----------|
| SERVICO | S | success | Dia de trabalho |
| FOLGA | F | info | Dia de descanso regular |
| FERIAS | FE | primary | Periodo de ferias |
| LICENCA_MEDICA | LM | warning | Afastamento medico |
| LICENCA_PREMIO | LP | info | Licenca premio |
| FALTA | FA | danger | Ausencia nao justificada |
| DISPENSA | D | secondary | Dispensa autorizada |

#### 8.4 Funcionalidades
- Visualizacao em calendario mensal
- Geracao automatica baseada no regime
- Edicao individual de dias
- Edicao em lote (drag-and-drop)
- Contagem de servicos, folgas e ausencias
- Validacao de minimo de agentes por turno
- Publicacao (bloqueia edicao)
- Exportacao para PDF/Excel
- Impressao formatada

**Metodos uteis:**
- `getMesNome()`, `getMesAnoFormatado()`
- `getPrimeiroDia()`, `getUltimoDia()`, `getTotalDias()`
- `isPodeEditar()`, `isPodePublicar()`, `isPodeExcluir()`
- `getTotalServicos()`, `getTotalFolgas()`, `getTotalAusencias()`

---

### 9. Trocas de Plantao

Sistema para solicitacao e aprovacao de trocas entre GCMs.

#### 9.1 Fluxo de Troca
1. **Solicitante** cria pedido de troca indicando substituto
2. **Substituto** aceita ou recusa a troca
3. **Supervisor** aprova ou rejeita a solicitacao
4. Se aprovada, a escala e atualizada automaticamente

#### 9.2 Status da Troca (StatusTroca)

| Status | Descricao |
|--------|-----------|
| PENDENTE | Aguardando resposta do substituto |
| ACEITA_SUBSTITUTO | Aceita pelo substituto, aguardando supervisor |
| REJEITADA_SUBSTITUTO | Recusada pelo substituto |
| APROVADA | Aprovada e efetivada |
| REJEITADA_SUPERVISOR | Rejeitada pelo supervisor |
| CANCELADA | Cancelada pelo solicitante |

#### 9.3 Dados da Troca
- GCM solicitante (FK)
- GCM substituto (FK)
- Data da troca
- Escala de referencia (FK)
- Motivo da solicitacao
- Observacoes do substituto
- Observacoes do aprovador
- Datas de cada etapa
- Usuario criador e aprovador

**Metodos de verificacao:**
- `isPendente()`, `isAguardandoAprovacao()`
- `isAprovada()`, `isRejeitada()`, `isCancelada()`
- `isPodeAceitar()`, `isPodeAprovar()`, `isPodeCancelar()`

#### 9.4 Regras de Negocio e Prazos

O sistema implementa regras de prazo para garantir organizacao nas trocas:

| Regra | Descricao |
|-------|-----------|
| **Antecedencia minima** | Solicitacoes devem ser feitas com pelo menos **3 dias uteis** de antecedencia |
| **Prazo do supervisor** | Apos aceite do substituto, supervisor tem **2 dias uteis** para aprovar/rejeitar |
| **Dias uteis** | Segunda a Sexta (exclui sabados e domingos) |

**Antecedencia Minima (3 dias uteis)**
- Solicitacoes devem ser feitas com pelo menos 3 dias uteis antes da data da troca
- Dias uteis = Segunda a Sexta (exclui sabados e domingos)
- Solicitacoes com antecedencia insuficiente sao rejeitadas automaticamente
- Mensagem de erro informa a antecedencia atual

**Prazo do Supervisor (2 dias uteis)**
- Apos o substituto aceitar, o supervisor tem 2 dias uteis para avaliar
- O campo `dataLimiteSupervisor` e calculado automaticamente
- Indicadores visuais alertam quando o prazo esta proximo ou expirado

**Campos adicionais no modelo:**
- `dataLimiteSupervisor` - Prazo limite para aprovacao (LocalDate)

**Metodos de verificacao de prazo:**
- `isPrazoSupervisorExpirado()` - true se prazo passou
- `isPrazoSupervisorProximo()` - true se <=1 dia util restante
- `getDiasRestantesSupervisor()` - quantidade de dias uteis restantes

**Classe utilitaria:** `DiaUtilUtil` em `util/DiaUtilUtil.java`
- Centraliza calculos de dias uteis
- Considera apenas dias da semana (seg-sex)
- Pode ser expandida para incluir feriados futuramente

#### 9.5 Indicadores Visuais de Prazo

Nas telas de listagem de trocas aguardando aprovacao:

| Indicador | Condicao | Aparencia |
|-----------|----------|-----------|
| Prazo proximo | <=1 dia util restante | Badge amarelo com icone de relogio |
| Prazo expirado | Prazo passou | Badge vermelho com "Atrasado" |
| Prazo normal | >1 dia util | Sem indicador adicional |

Estes indicadores aparecem tanto na versao desktop quanto mobile, auxiliando supervisores a priorizar avaliacoes urgentes.

#### 9.6 Troca com Multiplas Datas
- Permite solicitar troca para varios dias de uma vez
- Cada dia tem status individual (TrocaPlantaoItem)
- Status por item: PENDENTE, EFETIVADO, FALHOU

---

### 9.7 Ocorrencias de Escala

Sistema para registro de ocorrencias diarias durante o turno (faltas, atestados, trocas, etc.).

**Acesso:** Menu Efetivo > Escalas > Ver Escala > Aba Ocorrencias

#### Tipos de Ocorrencia (TipoOcorrencia)

| Tipo | Descricao | Badge | Exige Substituto | Gera Debito B.H. |
|------|-----------|-------|------------------|------------------|
| ATESTADO | Atestado Medico | warning | Sim | Nao |
| FALTA | Falta | danger | Nao | Sim |
| TROCA | Troca de Plantao | info | Sim | Sim |
| DISPENSA | Dispensa | secondary | Nao | Nao |
| COBERTURA | Cobertura Extra | success | Sim | Nao |
| LICENCA | Licenca | primary | Nao | Nao |
| FERIAS | Ferias | primary | Nao | Nao |
| ATRASO | Atraso | warning | Nao | Nao |

#### Dados da Ocorrencia (EscalaOcorrencia)
- Escala associada (FK)
- Data da ocorrencia
- Tipo de ocorrencia
- GCM original (quem faltou/trocou)
- GCM substituto (quem cobriu, quando aplicavel)
- Motivo
- Anexo (atestado, documento)
- Status resolvida (sim/nao)
- Usuario que criou/atualizou
- Data/hora de criacao/atualizacao

#### Funcionalidades
- Registro de faltas e ausencias
- Atribuicao de substitutos
- Upload de anexos (atestados)
- Integracao com banco de horas
- Historico completo por escala

---

### 9.6 Historico de Escalas

Sistema de auditoria para rastreamento de todas as alteracoes feitas em escalas.

**Acesso:** Menu Efetivo > Escalas > Ver Escala > Aba Historico

#### Tipos de Alteracao (TipoAlteracaoEscala)

| Tipo | Descricao | Badge |
|------|-----------|-------|
| ESCALA_CRIADA | Escala criada | success |
| ESCALA_PUBLICADA | Escala publicada | primary |
| ESCALA_ENCERRADA | Escala encerrada | secondary |
| ESCALA_DUPLICADA | Escala duplicada | info |
| ITEM_ADICIONADO | GCM adicionado | success |
| ITEM_REMOVIDO | GCM removido | danger |
| ITEM_ALTERADO | Item alterado | warning |
| GERACAO_AUTOMATICA | Geracao automatica | info |
| ESCALA_LIMPA | Escala limpa | warning |
| OCORRENCIA_REGISTRADA | Ocorrencia registrada | warning |
| SUBSTITUTO_ATRIBUIDO | Substituto atribuido | success |

#### Dados do Historico (EscalaHistorico)
- Escala associada (FK)
- Tipo de alteracao
- Descricao legivel da alteracao
- GCM afetado (quando aplicavel)
- Data afetada (quando aplicavel)
- Usuario que fez a alteracao (FK)
- Data/hora da criacao
- Dados anteriores (JSON)
- Dados novos (JSON)

---

### 9.7 Banco de Horas

Sistema de controle de debitos e creditos entre GCMs gerados por trocas de plantao.

**Acesso:** Menu Efetivo > Banco de Horas (`/efetivo/banco-horas`)

#### Conceito
- Quando GCM A troca com GCM B, o B cobre o plantao de A
- Isso gera um debito: A deve 1 dia a B
- Quando A cobrir B no futuro, o debito e compensado automaticamente

#### Status do Banco de Horas (StatusBancoHoras)

| Status | Descricao |
|--------|-----------|
| PENDENTE | Debito ainda nao compensado |
| COMPENSADO | Debito quitado por troca inversa |
| CANCELADO | Registro cancelado manualmente |

#### Dados do Registro (BancoHoras)
- GCM devedor (quem foi coberto)
- GCM credor (quem cobriu)
- Quantidade de dias (normalmente 1)
- Data do plantao
- Troca de origem (FK)
- Troca de compensacao (FK, quando compensado)
- Status
- Data de criacao e compensacao
- Observacao

#### Funcionalidades
- Registro automatico ao aprovar troca
- Compensacao automatica em trocas inversas
- Sugestao de substitutos que devem dias
- Compensacao manual pelo supervisor
- Dashboard com rankings de credores/devedores
- Historico completo por GCM

---

### 9.8 Sistema de Notificacoes

Sistema de notificacoes internas para comunicacao automatica com usuarios.

**Acesso:** Icone de sino no header do sistema ou `/notificacoes`

#### Tipos de Notificacao (TipoNotificacao)

| Tipo | Titulo | Badge | Descricao |
|------|--------|-------|-----------|
| **Escalas** ||||
| ESCALA_PUBLICADA | Escala Publicada | info | Uma nova escala foi publicada |
| ESCALA_ALTERADA | Alteracao na Escala | warning | Houve alteracao na sua escala |
| ESCALADO_SERVICO | Escalado para Servico | success | Voce foi escalado para servico |
| REMOVIDO_ESCALA | Removido da Escala | danger | Voce foi removido da escala |
| **Trocas de Plantao** ||||
| TROCA_SOLICITADA | Solicitacao de Troca | info | Voce recebeu uma solicitacao de troca |
| TROCA_APROVADA | Troca Aprovada | success | Sua troca foi aprovada |
| TROCA_RECUSADA | Troca Recusada | danger | Sua troca foi recusada |
| **Banco de Horas** ||||
| HORAS_CREDITADAS | Horas Creditadas | success | Horas foram creditadas no seu banco |
| HORAS_DEBITADAS | Horas Debitadas | warning | Horas foram debitadas do seu banco |
| **Alertas** ||||
| ALERTA_DOCUMENTO | Alerta de Documento | warning | Documento proximo do vencimento |
| ALERTA_FERIAS | Alerta de Ferias | info | Suas ferias estao proximas |
| **Sistema** ||||
| AVISO_SISTEMA | Aviso do Sistema | info | Aviso importante do sistema |
| LEMBRETE | Lembrete | secondary | Lembrete do sistema |

#### Dados da Notificacao
- Tipo de notificacao
- Titulo e mensagem
- Usuario destinatario (FK)
- GCM relacionado (FK, opcional)
- Link para navegacao
- Status lida/nao lida
- Data/hora de criacao e leitura
- Referencia (tipo e ID da entidade relacionada)

#### Funcionalidades
- Dropdown de notificacoes no header
- Contador de nao lidas
- Marcar como lida individualmente
- Marcar todas como lidas
- Pagina completa de notificacoes
- Tempo decorrido em formato legivel ("5 min atras", "2h atras")
- Geracao automatica em eventos do sistema

---

### 10. Abastecimentos

Controle de combustivel das viaturas.

#### 10.1 Registro de Abastecimento
- Viatura (FK)
- Data/Hora
- Litros abastecidos (BigDecimal)
- Valor total (BigDecimal)
- Preco por litro (calculado)
- KM atual
- Posto de combustivel
- Tipo de combustivel (TipoCombustivel)
- Foto do comprovante (BYTEA)
- Responsavel (FK Usuario)
- Observacao

#### 10.2 Tipos de Combustivel (TipoCombustivel)
- Gasolina Comum
- Gasolina Aditivada
- Etanol
- Diesel
- Diesel S10
- GNV

#### 10.3 Calculos Automaticos
- Preco por litro
- Consumo medio (km/l)
- Autonomia estimada

**Metodos de formatacao:**
- `getLitrosFormatado()`, `getValorFormatado()`, `getPrecoLitroFormatado()`
- `calcularConsumo(Integer kmAnterior)`

---

### 11. Manutencoes

Controle de manutencoes preventivas e corretivas.

#### 11.1 Categorias
| Categoria | Descricao |
|-----------|-----------|
| PREVENTIVA | Manutencao programada |
| CORRETIVA | Reparo de problema |

#### 11.2 Tipos de Manutencao
- Troca de Oleo
- Revisao Geral
- Troca de Pneus
- Freios
- Suspensao
- Eletrica
- Funilaria
- Outros

#### 11.3 Prioridades
| Prioridade | Descricao |
|------------|-----------|
| BAIXA | Pode aguardar |
| MEDIA | Programar em breve |
| ALTA | Realizar o mais rapido possivel |
| URGENTE | Atencao imediata |

#### 11.4 Dados da Manutencao
- Viatura (FK)
- Data
- Tipo e categoria
- Descricao detalhada (ate 2000 caracteres)
- Custo (BigDecimal)
- KM atual
- Oficina
- Status (concluida/pendente)
- Agendamento (data/km previsao)
- Documentacao (numero NF, numero OS)
- Pecas trocadas
- Garantia (meses, data ate)
- Foto/comprovante (BYTEA)
- Observacoes

#### 11.5 Status de Agendamento
| Status | Descricao |
|--------|-----------|
| CONCLUIDA | Manutencao realizada |
| ATRASADA | Passou da data/km prevista |
| PROXIMA | Dentro de 7 dias ou 500km |
| AGENDADA | Programada para o futuro |
| PENDENTE | Sem data definida |

**Metodos de verificacao:**
- `isAgendada()`, `isAtrasada()`, `isProximaVencer()`
- `getStatusAgendamento()`

---

### 12. Checklist de Viaturas

Verificacao do estado da viatura em diferentes momentos.

#### 12.1 Tipos de Checklist (TipoChecklist)
| Tipo | Momento |
|------|---------|
| SAIDA | Inicio do plantao |
| RETORNO | Fim do plantao |
| TROCA_TURNO | Passagem de servico |

#### 12.2 Itens Verificados

**Parte Externa:**
- Pneus, Farois, Lanternas
- Retrovisores, Lataria, Vidros

**Equipamentos de Sinalizacao:**
- Giroflex, Sirene

**Itens Obrigatorios:**
- Estepe, Macaco, Triangulo, Extintor

**Documentacao:**
- Documentos do veiculo

**Interior e Limpeza:**
- Limpeza interna/externa
- Ar condicionado, Radio

**Niveis:**
- Combustivel, Oleo, Agua

#### 12.3 Status de Cada Item (StatusItem)
| Status | Descricao |
|--------|-----------|
| NAO_VERIFICADO | Nao checado |
| OK | Em perfeitas condicoes |
| ATENCAO | Requer atencao |
| PROBLEMA | Problema identificado |

#### 12.4 Avarias
- Indicacao de avaria
- Descricao da avaria
- Foto da avaria

---

### 13. Equipamentos de Viatura

Controle de equipamentos vinculados a cada viatura.

#### 13.1 Tipos de Equipamento (TipoEquipamento)
- Radio Comunicador
- Giroflex, Sirene
- Colete Balistico
- Extintor, Cone de Sinalizacao, Triangulo
- Lanterna, Megafone
- GPS/Rastreador, Camera
- Kit Primeiros Socorros
- Algema, Cobertor
- Outro

#### 13.2 Dados do Equipamento
- Tipo (TipoEquipamento)
- Descricao
- Patrimonio
- Numero de serie
- Data de instalacao
- Data de validade
- Status operacional
- Observacao

#### 13.3 Alertas
- Equipamento vencido
- Equipamento proximo de vencer (30 dias)
- Equipamento nao operacional

---

### 14. Modulo Corregedoria

Sistema completo de gestao disciplinar com auditoria de todas as acoes.

**Acesso:** Menu Corregedoria (`/corregedoria`) - restrito a perfil CORREGEDOR e ADMIN

#### 14.1 Denuncias

Registro e acompanhamento de denuncias contra GCMs.

**Status de Denuncia (StatusDenuncia):**
- RECEBIDA: Denuncia registrada
- EM_ANALISE: Em analise pela corregedoria
- PROCEDENTE: Denuncia considerada procedente
- IMPROCEDENTE: Denuncia considerada improcedente
- ARQUIVADA: Denuncia arquivada

**Tipos de Denuncia (TipoDenuncia):**
- INTERNA: Oriunda de outro GCM
- EXTERNA: Oriunda de cidadao ou orgao externo

**Endpoints:**
- `GET /corregedoria/denuncias` - Lista de denuncias
- `POST /corregedoria/denuncias/salvar` - Registrar denuncia
- `POST /corregedoria/denuncias/{id}/iniciar-analise` - Iniciar analise
- `POST /corregedoria/denuncias/{id}/parecer` - Emitir parecer

#### 14.2 Sindicancias

Processos de investigacao para apuracao de fatos.

**Status de Sindicancia (StatusSindicancia):**
- EM_ANDAMENTO: Sindicancia em curso
- SUSPENSA: Temporariamente suspensa
- CONCLUIDA_PROCEDENTE: Concluida com procedencia
- CONCLUIDA_IMPROCEDENTE: Concluida sem procedencia
- ARQUIVADA: Arquivada
- CONVERTIDA_PAD: Convertida em PAD

**Funcionalidades:**
- Instauracao de sindicancia
- Prorrogacao de prazo
- Registro de depoimentos
- Anexacao de documentos
- Conclusao com parecer

#### 14.3 PAD (Processo Administrativo Disciplinar)

Processo formal para apuracao de irregularidades graves.

**Status do PAD (StatusPAD):**
- INSTAURADO: PAD instaurado
- EM_INSTRUCAO: Fase de instrucao
- INDICIADO: Acusado foi indiciado
- DEFESA_APRESENTADA: Defesa foi apresentada
- EM_JULGAMENTO: Em fase de julgamento
- ABSOLVIDO: Acusado absolvido
- CONDENADO: Acusado condenado
- ARQUIVADO: PAD arquivado

**Funcionalidades:**
- Instauracao de PAD
- Inicio de instrucao
- Indiciamento do acusado
- Registro de defesa
- Julgamento final
- Aplicacao de penalidade

#### 14.4 Penalidades

Registro e controle de penalidades aplicadas.

**Tipos de Penalidade (TipoPenalidade):**
- ADVERTENCIA_VERBAL
- ADVERTENCIA_ESCRITA
- REPREENSAO
- SUSPENSAO
- DEMISSAO

**Funcionalidades:**
- Registro de penalidade
- Definicao de datas de suspensao
- Marcacao como cumprida
- Registro de recursos
- Julgamento de recursos

#### 14.5 Auditoria da Corregedoria

Sistema de rastreamento de todas as acoes no modulo.

**Acesso:** `/corregedoria/auditoria`

**Entidades Auditadas (TipoEntidadeAuditoria):**
- DENUNCIA
- SINDICANCIA
- PAD
- PENALIDADE
- DEPOIMENTO
- ANEXO

**Tipos de Acao (TipoAcaoAuditoria):**

| Categoria | Acoes |
|-----------|-------|
| **Gerais** | Criar, Atualizar, Excluir, Visualizar |
| **Denuncia** | Registrar, Iniciar Analise, Emitir Parecer, Arquivar |
| **Sindicancia** | Instaurar, Prorrogar, Concluir, Suspender |
| **PAD** | Instaurar, Iniciar Instrucao, Indiciar, Registrar Defesa, Julgar, Prorrogar |
| **Penalidade** | Aplicar, Definir Suspensao, Marcar Cumprida, Registrar Recurso, Julgar Recurso |
| **Depoimento** | Adicionar, Remover |
| **Anexo** | Adicionar, Remover |

**Dados Registrados:**
- Tipo de entidade e ID
- Identificador legivel (protocolo, numero)
- Tipo de acao realizada
- Descricao e detalhes
- Valores anteriores e novos (JSON)
- Campos alterados
- Status anterior e novo
- Usuario (ID, nome, login)
- Data/hora
- IP, User-Agent, Session ID
- GCM relacionado (quando aplicavel)

**Funcionalidades:**
- Timeline de acoes por entidade
- Filtros por tipo, periodo, usuario
- Historico completo por GCM
- Identificacao de acoes criticas
- Exportacao de logs

---

### 15. Monitoramento Operacional

#### 14.1 Mapa de Calor de Ocorrencias

Visualizacao geografica da distribuicao de ocorrencias.

**Acesso:** Menu Operacional > Mapa de Calor (`/talao/mapa`)

**Funcionalidades:**
- Mapa interativo com Leaflet + OpenStreetMap
- Heatmap de concentracao de ocorrencias
- Filtros por periodo, natureza, turno
- Clusterizacao de marcadores
- Popup com detalhes da ocorrencia
- Centrado em Jales-SP por padrao

#### 14.2 Monitoramento de Clima

Painel de condicoes meteorologicas em tempo real para planejamento operacional.

**Acesso:** Menu Operacional > Clima (`/monitoramento/clima`)

**Integracao com:**
- **Windy.com**: Mapa interativo com radar, vento, temperatura
- **Open-Meteo API**: Previsao horaria e 7 dias

**Informacoes exibidas:**
- Temperatura atual e sensacao termica
- Umidade relativa do ar
- Velocidade e direcao do vento
- Probabilidade de precipitacao
- Previsao por hora (proximas 24h)
- Previsao para os proximos 7 dias
- Condicoes meteorologicas (ensolarado, nublado, chuva, etc.)

**Recursos visuais:**
- Gradientes contextuais baseados no clima
- Icones coloridos por tipo de condicao
- Indicadores de probabilidade de chuva
- Destaque para "Hoje" na previsao
- Mapa Windy embarcado (sem limite de uso)

**Codigos WMO de condicoes:**
- 0: Ceu limpo
- 1-3: Parcialmente nublado
- 45-48: Neblina
- 51-67: Chuva
- 71-77: Neve
- 80-82: Pancadas de chuva
- 95-99: Tempestade

---

### 15. Central de Alertas

Sistema centralizado de alertas do sistema.

#### 14.1 Tipos de Alerta
| Tipo | Descricao | Cor |
|------|-----------|-----|
| CRITICO | Atencao imediata | danger |
| URGENTE | Resolver em breve | warning |
| ATENCAO | Monitorar | info |

#### 14.2 Categorias de Alerta
- **DOCUMENTACAO**: Vencimentos de documentos
- **MANUTENCAO**: Viaturas com manutencao pendente
- **EQUIPAMENTO**: Equipamentos vencidos/inoperantes
- **CHECKLIST**: Checklists pendentes
- **ESCALA**: Escalas nao publicadas
- **OCORRENCIA**: Taloes abertos ha muito tempo
- **GCM**: Alertas de GCMs (porte, CNH, etc.)

#### 14.3 Alertas Gerados Automaticamente
- Viaturas com documentacao vencida
- Viaturas que precisam de manutencao
- Viaturas com troca de oleo pendente
- Viaturas com revisao pendente
- GCMs com porte vencido
- GCMs com CNH vencida
- Equipamentos vencidos
- Manutencoes atrasadas
- Escalas nao publicadas

---

### 15. Relatorios

#### 15.1 Relatorios de Taloes
- Exportacao para Excel (.xlsx) com Apache POI
- Exportacao para PDF com OpenPDF
- Filtros por operador, data, natureza, viatura

#### 15.2 Relatorios de Manutencoes
- Exportacao para Excel
- Exportacao para PDF
- Filtro por viatura e periodo

#### 15.3 Impressao de Talao Individual
- PDF formatado para impressao
- Inclui todos os dados do talao
- Guarnicao, envolvidos, anexos
- Espacos para assinatura

#### 15.4 Relatorios Diarios
- Dashboard de atividades do dia
- Estatisticas por turno
- Exportacao consolidada

### 15.5 Relatorio de Checklist Individual
Exportacao completa de um checklist especifico em PDF:
- **Localizacao:** Central de Relatorios > Exportar Frota > Exportar Checklist Individual
- **Filtros disponiveis:** Por viatura, por periodo
- **Conteudo do PDF:**
  - Cabecalho institucional
  - Dados da viatura (prefixo, placa, modelo)
  - Data/hora, tipo (SAIDA/RETORNO), KM, responsavel
  - Status geral com contagem de problemas/atencoes
  - Todos os 20 itens verificados com status colorido
  - Descricao da avaria (se houver)
  - **Foto da avaria** (se houver) - redimensionada automaticamente
  - Observacoes
  - Rodape com data de geracao

#### 15.6 Dados Exportados (Taloes)
- Numero, Data/Hora abertura e fechamento
- Natureza, Local, Viatura
- GCM, Operador
- KM inicial, final e rodados
- Classificacao e resultado

---

## Estrutura de Dados

### DTOs (Data Transfer Objects)

#### TalaoCriacaoDTO
```
- naturezaId: Long (obrigatorio)
- viaturaId: Long (obrigatorio)
- gcmSolicitanteId: Long (obrigatorio)
- local: String (3-500 caracteres, obrigatorio)
- kmInicial: Integer (0-9999999, obrigatorio)
- observacoes: String (ate 2000)
- latitude: Double (-90 a 90)
- longitude: Double (-180 a 180)
```

#### TalaoFechamentoDTO
```
- kmFinal: Integer (obrigatorio)
- classificacao: ClassificacaoTalao
- tipoResultado: TipoResultado
- narrativa: String (ate 5000)
- encaminhamento: String (ate 200)
```

#### ApiResponse<T>
```
- success: boolean
- message: String
- data: T (generico)
- errors: List<String>
- timestamp: LocalDateTime

Metodos estaticos:
- success(data): ApiResponse
- success(data, message): ApiResponse
- error(message): ApiResponse
- error(message, errors): ApiResponse
- validationError(errors): ApiResponse
```

### Excecoes Customizadas

| Excecao | HTTP Status | Uso |
|---------|-------------|-----|
| BusinessException | 400 | Erros de regra de negocio |
| ResourceNotFoundException | 404 | Recurso nao encontrado |
| ValidationException | 400 | Erros de validacao |
| AccessDeniedException | 403 | Acesso negado por permissao |

---

## API/Endpoints Principais

### Autenticacao
- `GET /login` - Tela de login
- `POST /login` - Autenticar usuario
- `GET /logout` - Encerrar sessao

### Dashboard
- `GET /` - Redireciona para gestao
- `GET /gestao/taloes` - Dashboard de taloes
- `GET /gestao/frota` - Dashboard de frota
- `GET /gestao/efetivo` - Dashboard de efetivo

### Taloes
- `GET /talao` - Listar taloes
- `GET /talao/form` - Form novo talao
- `POST /talao/save` - Salvar talao
- `GET /talao/{id}` - Ver detalhes
- `GET /talao/{id}/editar` - Editar talao
- `PUT /talao/{id}` - Atualizar
- `GET /talao/{id}/fechar` - Form fechamento
- `PUT /talao/{id}/fechar` - Fechar talao
- `GET /talao/{id}/pdf` - Download PDF
- `DELETE /talao/{id}` - Deletar (apenas abertos)

### Efetivo
- `GET /efetivo/agentes` - Listar GCMs
- `GET /efetivo/agentes/novo` - Form novo GCM
- `POST /efetivo/agentes/save` - Salvar GCM
- `GET /efetivo/agentes/{id}` - Ver detalhes
- `GET /efetivo/agentes/{id}/editar` - Editar
- `PUT /efetivo/agentes/{id}` - Atualizar
- `GET /efetivo/agentes/{id}/foto` - Obter foto

### Escalas
- `GET /efetivo/escalas` - Listar escalas
- `GET /efetivo/escalas/criar` - Nova escala
- `POST /efetivo/escalas/save` - Salvar
- `GET /efetivo/escalas/{id}` - Ver detalhes
- `GET /efetivo/escalas/{id}/editar` - Editar
- `GET /efetivo/escalas/{id}/publicar` - Publicar
- `GET /efetivo/escalas/{id}/imprimir` - Impressao

### Turnos
- `GET /efetivo/turnos` - Listar turnos
- CRUD completo

### Trocas de Plantao
- `GET /efetivo/trocas` - Listar trocas
- `GET /efetivo/trocas/nova` - Nova solicitacao
- `GET /efetivo/trocas/{id}` - Ver detalhes
- `POST /efetivo/trocas/{id}/cancelar` - Cancelar solicitacao
- Workflow: aceitar, rejeitar, aprovar, cancelar

### Trocas de Plantao (Mobile)
- `GET /mobile/trocas` - Lista de trocas do usuario
- `GET /mobile/trocas/nova` - Form nova solicitacao
- `POST /mobile/trocas/solicitar` - Criar solicitacao
- `GET /mobile/trocas/{id}` - Detalhes de uma troca
- `POST /mobile/trocas/{id}/aceitar` - Aceitar troca (substituto)
- `POST /mobile/trocas/{id}/recusar` - Recusar troca (substituto)
- `POST /mobile/trocas/{id}/aprovar` - Aprovar (supervisor)
- `POST /mobile/trocas/{id}/rejeitar` - Rejeitar (supervisor)
- `POST /mobile/trocas/{id}/cancelar` - Cancelar solicitacao
- `GET /mobile/trocas/dias-servico` - AJAX dias de servico para calendario

### Banco de Horas
- `GET /efetivo/banco-horas` - Dashboard e rankings
- `GET /efetivo/banco-horas?gcmId={id}` - Filtrar por GCM
- `POST /efetivo/banco-horas/{id}/compensar` - Compensar manualmente
- `POST /efetivo/banco-horas/{id}/cancelar` - Cancelar registro

### Cadastros
- `/cadastros/viaturas` - Gestao de viaturas
- `/cadastros/naturezas` - Gestao de naturezas
- `/usuarios` - Gestao de usuarios

### Frota
- `/abastecimentos` - Abastecimentos
- `/manutencoes` - Manutencoes
- `/checklists` - Checklists
- `/equipamentos` - Equipamentos

### Relatorios
- `/gestao/relatorios` - Central de relatorios
- `/gestao/relatorios/diarios` - Relatorios diarios

### Alertas
- `/alertas` - Central de alertas

### Corregedoria
- `GET /corregedoria` - Dashboard da corregedoria
- `GET /corregedoria/denuncias` - Lista de denuncias
- `POST /corregedoria/denuncias/salvar` - Registrar denuncia
- `GET /corregedoria/denuncias/{id}` - Ver denuncia
- `POST /corregedoria/denuncias/{id}/iniciar-analise` - Iniciar analise
- `POST /corregedoria/denuncias/{id}/parecer` - Emitir parecer
- `GET /corregedoria/sindicancias` - Lista de sindicancias
- `POST /corregedoria/sindicancias/salvar` - Instaurar sindicancia
- `POST /corregedoria/sindicancias/{id}/prorrogar` - Prorrogar prazo
- `POST /corregedoria/sindicancias/{id}/concluir` - Concluir sindicancia
- `GET /corregedoria/pads` - Lista de PADs
- `POST /corregedoria/pads/salvar` - Instaurar PAD
- `POST /corregedoria/pads/{id}/iniciar-instrucao` - Iniciar instrucao
- `POST /corregedoria/pads/{id}/indiciar` - Indiciar acusado
- `POST /corregedoria/pads/{id}/defesa` - Registrar defesa
- `POST /corregedoria/pads/{id}/julgar` - Julgar PAD
- `GET /corregedoria/penalidades` - Lista de penalidades
- `POST /corregedoria/penalidades/aplicar` - Aplicar penalidade
- `POST /corregedoria/penalidades/{id}/cumprida` - Marcar como cumprida
- `GET /corregedoria/auditoria` - Timeline de auditoria
- `GET /corregedoria/gcm/{id}/historico` - Historico de GCM

### Notificacoes
- `GET /notificacoes` - Lista de notificacoes
- `GET /notificacoes/dropdown` - Fragment para dropdown (HTMX)
- `POST /notificacoes/{id}/ler` - Marcar como lida
- `POST /notificacoes/ler-todas` - Marcar todas como lidas
- `GET /notificacoes/nao-lidas/count` - Contador de nao lidas

### Monitoramento
- `GET /monitoramento/clima` - Painel de clima
- `GET /talao/mapa` - Mapa de calor de ocorrencias

### Ocorrencias de Escala
- `GET /efetivo/escalas/{id}/ocorrencias` - Lista de ocorrencias
- `GET /efetivo/escalas/{id}/ocorrencias/nova` - Form nova ocorrencia
- `POST /efetivo/escalas/{id}/ocorrencias/salvar` - Salvar ocorrencia
- `POST /efetivo/escalas/ocorrencias/{id}/resolver` - Marcar como resolvida

### Documentacao API
- `/swagger-ui.html` - Interface Swagger
- `/v3/api-docs` - OpenAPI JSON

---

## Configuracoes

### application.properties
```properties
# Banco de dados
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/gcm_jales}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:1234}

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Thymeleaf
spring.thymeleaf.cache=false

# Servidor
server.port=8080

# Upload de arquivos
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=12MB
app.upload.dir=uploads

# Swagger
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/swagger-ui.html
```

### Variaveis de Ambiente (.env)
```
DB_URL=jdbc:postgresql://localhost:5432/gcm_jales
DB_USERNAME=postgres
DB_PASSWORD=sua_senha
```

---

## Seguranca

### Controle de Acesso
- Autenticacao obrigatoria
- Sessoes seguras
- Senhas criptografadas (BCrypt)
- Protecao contra CSRF

### Rate Limiting para Login
O sistema implementa protecao contra ataques de forca bruta:
- **Maximo de tentativas:** 5 por IP
- **Tempo de bloqueio:** 15 minutos apos exceder tentativas
- **Implementacao:** Caffeine cache (sem dependencias externas)
- **Feedback ao usuario:** Mostra tentativas restantes e tempo de bloqueio

**Componentes:**
- `LoginRateLimitingService`: Gerencia contadores e bloqueios por IP
- `LoginRateLimitFilter`: Intercepta POST /login e verifica bloqueio
- `CustomAuthenticationHandler`: Registra falhas e limpa contador em sucesso

### Validacao de Forca de Senha
Senhas devem atender aos seguintes requisitos:
- Minimo de 8 caracteres
- Ao menos 1 letra maiuscula
- Ao menos 1 letra minuscula
- Ao menos 1 numero

**Aplicacao:**
- Criacao de novos usuarios
- Alteracao de senha de usuarios existentes
- Validacao via `UsuarioService.validarForcaSenha()`

### Headers de Seguranca
- X-Frame-Options: DENY (protecao clickjacking)
- Content-Security-Policy
- X-Content-Type-Options: nosniff
- Referrer-Policy: strict-origin-when-cross-origin
- Permissions-Policy: geolocation, camera

### Permissoes por Perfil

| Funcionalidade | ADMIN | COMANDANTE | INSPETOR | AGENTE |
|----------------|-------|------------|----------|--------|
| Ver todos os taloes | Sim | Sim | Turno | Proprios |
| Gerenciar usuarios | Sim | Nao | Nao | Nao |
| Gerenciar escalas | Sim | Sim | Sim | Nao |
| Aprovar trocas | Sim | Sim | Sim | Nao |
| Cadastros basicos | Sim | Sim | Sim | Sim |
| Criar taloes | Sim | Sim | Sim | Sim |
| Exportar relatorios | Sim | Sim | Sim | Filtrado |

### Auditoria
- Campos automaticos: createdAt, updatedAt
- Campos de usuario: createdBy, updatedBy
- Implementacao via JPA Auditing (AuditorAware)

---

## Performance e Otimizacoes

### Cache Caffeine
- GCMs listados (TTL: 30 min)
- Naturezas
- Grupos de natureza

### Fetch Joins
- Metodo `findByStatusWithRelations()` em TalaoRepository
- Evita N+1 queries

### Paginacao
- Default 10-15 itens por pagina
- PageRequest do Spring Data

### Indices do Banco
- `naturezas.codigo`, `naturezas.grupo_id`
- `escala_itens.escala_id`, `escala_itens.gcm_id`, `escala_itens.data`
- `taloes.numero`, `taloes.status`, `taloes.data_hora_abertura`
- `gcms.matricula`, `gcms.situacao`, `gcms.posto`

---

## Fluxos de Trabalho

### Fluxo Operacional - Registro de Ocorrencia

```
1. Login no sistema
2. Dashboard - Verificar taloes abertos
3. Novo Talao
   - Selecionar natureza
   - Informar local
   - Selecionar viatura e KM
   - Identificar GCM solicitante
4. Durante atendimento
   - Adicionar guarnicao
   - Cadastrar envolvidos
   - Anexar fotos/documentos
   - Registrar narrativa
5. Fechamento
   - Informar KM final
   - Selecionar classificacao
   - Selecionar resultado
   - Adicionar observacoes
   - Fechar talao
6. Exportar/Imprimir se necessario
```

### Fluxo Operacional - Gestao de Frota

```
1. Inicio do turno
   - Checklist de saida
   - Registrar KM
   - Verificar alertas
2. Durante o turno
   - Registrar abastecimentos
   - Reportar problemas
3. Fim do turno
   - Checklist de retorno
   - Registrar KM final
```

### Fluxo Administrativo - Escala de Servico

```
1. Criar nova escala (mes/turno)
2. Gerar itens baseado no regime
3. Ajustar manualmente se necessario
4. Validar minimo de agentes
5. Publicar escala (bloqueia edicao)
6. Gerenciar trocas de plantao
7. Arquivar escala ao fim do mes
```

### Fluxo de Troca de Plantao

```
1. Solicitante cria pedido de troca
2. Sistema notifica substituto
3. Substituto aceita ou recusa
   - Se recusada: fim do fluxo
4. Supervisor avalia a solicitacao
5. Supervisor aprova ou rejeita
   - Se aprovada: escala atualizada automaticamente
```

---

## Deployment

### Desenvolvimento
- Java 17 JDK
- PostgreSQL 15+ local
- Maven 3.9+
- IDE: IntelliJ IDEA / VS Code

### Producao
- Tomcat 10.1+ (externo)
- PostgreSQL 15+ (servidor)
- Variables de ambiente: DB_URL, DB_USERNAME, DB_PASSWORD
- Build: `mvn clean package`
- Deploy: `controlgcm.war` em CATALINA_HOME/webapps

---

## Estatisticas do Projeto

- **Total de Modelos (Entidades):** 69
- **Total de Controllers:** 30
- **Total de Services:** 33
- **Total de Repositories:** 27
- **Total de DTOs:** 9
- **Total de Excecoes:** 4
- **Total de Templates HTML:** 95+
- **Total de Configuracoes:** 9
- **Total de Testes:** 900+

---

## Melhorias de Frontend (Fev/2026)

### HTMX Modernizacao
- **Live Search**: Busca dinamica em tempo real na lista de taloes
- **Filtros Dinamicos**: Filtros de periodo, natureza e viatura sem reload
- **Auto-refresh KPIs**: Atualizacao automatica a cada 30 segundos
- **Delete com Fade**: Animacao suave ao excluir registros
- **Modal Dinamico**: Modais carregados via HTMX

### UX/UI Polish
- **Skeleton Loading**: Placeholders animados durante carregamento
- **Empty States**: Estados vazios com icones e CTAs
- **Button Loading**: Feedback visual em botoes durante submissao
- **Tabelas Responsivas**: Cards em dispositivos moveis

### Dashboard e Graficos
- **Filtros de Periodo**: Selecao dinamica de periodo nos graficos (7-365 dias)
- **Graficos Chart.js**: Evolucao diaria, por turno, por hora, por dia da semana
- **KPIs em Tempo Real**: Situacao atual, indicadores de eficiencia, padroes identificados

### Acessibilidade (WCAG)
- **ARIA Labels**: Todos os botoes de icone com `aria-label`
- **Modais Acessiveis**: `role="dialog"`, `aria-modal`, `aria-labelledby`
- **Tabelas**: `<caption>` e `aria-label` em tabelas
- **Focus Management**: `:focus-visible` para navegacao por teclado
- **Skip Links**: Link para pular ao conteudo principal

### Arquivos Principais de Frontend
```
src/main/resources/
├── static/
│   ├── css/style.css              # Estilos globais + componentes
│   └── js/
│       ├── app.js                 # Entry point
│       └── core/
│           ├── toast.js           # Sistema de notificacoes
│           ├── loading.js         # Loading states e HTMX integration
│           └── htmx-config.js     # Configuracao CSRF e eventos HTMX
└── templates/
    ├── fragments/
    │   ├── layout.html            # Layout base
    │   └── modal.html             # Modais reutilizaveis
    └── talao/fragments/
        └── table-rows.html        # Fragment para HTMX live search
```

---

## Correcoes e Melhorias (Fev/2026)

### Correcoes Criticas
- **Race Condition em Taloes:** Corrigido problema de numeracao duplicada usando `@Lock(PESSIMISTIC_WRITE)` e `Isolation.SERIALIZABLE`
- **Transacoes em ViaturaService:** Adicionado `@Transactional` para garantir consistencia
- **Paginacao em AlertaService:** Adicionado limite maximo (500) para prevenir OutOfMemory

### Correcoes de Alta Prioridade
- **Validacao de FK:** Substituido `orElse(null)` por `orElseThrow()` com `ResourceNotFoundException`
- **Invalidacao de Cache:** Adicionado `@CacheEvict` em todos os metodos que alteram estado no GcmService
- **Logging:** Adicionado logging estruturado em blocos try-catch silenciosos
- **Validacao de Indisponibilidade:** EscalaService agora verifica `gcm.isDisponivel()` antes de escalar

### Correcoes de Media Prioridade
- **Hierarquia de Excecoes:** Implementado `BusinessException`, `ValidationException`, `ResourceNotFoundException`
- **Validacao de Senha:** Regras de forca implementadas no UsuarioService
- **Rate Limiting:** Protecao contra forca bruta no login
- **Filtros de Exportacao:** Corrigido problema de strings vazias nos filtros de manutencoes

### Novos Recursos
- **Exportacao de Checklist Individual:** PDF completo com foto de avaria
- **Feedback de Login:** Mostra tentativas restantes e tempo de bloqueio

### Estatisticas de Testes
- **Total de testes:** 900+
- **Taxa de sucesso:** 100%
- **Testes pulados:** 1

#### Cobertura de Testes por Camada

| Camada | Arquivos de Teste | Testes |
|--------|-------------------|--------|
| **Services** | 31 | ~750 |
| **Controllers** | 8 | ~100 |
| **Repositories** | 8 | ~50 |
| **Util** | 1 | 26 |

#### Testes de Utilitarios

| Classe | Testes | Cobertura |
|--------|--------|-----------|
| **DiaUtilUtilTest** | 26 | isDiaUtil, diasUteisEntre, adicionarDiasUteis, proximoDiaUtil, temAntecedenciaSuficiente |

#### Testes de Controller (Alta Prioridade)

| Controller | Testes | Cobertura |
|------------|--------|-----------|
| **TalaoControllerTest** | 15 | CRUD, busca, fechamento, IDOR |
| **GcmControllerTest** | 10 | CRUD, foto, alertas |
| **CorregedoriaControllerTest** | 24 | Denuncias, Sindicancias, PADs, Penalidades |
| **ManutencaoControllerTest** | 8 | CRUD, filtros |
| **LoginControllerTest** | 4 | Acesso, parametros |
| **UsuarioControllerTest** | 12 | CRUD, vinculo GCM |
| **EscalaControllerTest** | 13 | CRUD, itens, publicacao, geracao |

---

## Versao

**Versao:** 2.5
**Data:** Fevereiro/2026
**Sistema:** Control GCM - Sistema de Gestao da Guarda Civil Municipal
**Desenvolvido para:** GCM Jales - SP
**Tecnologia:** Spring Boot 3.3.7 + Thymeleaf + HTMX + Chart.js
**Java:** 17
**Frontend:** HTMX 3.5.1, Chart.js 4.4.1, Bootstrap 5

### Changelog v2.5
- **Regras de Negocio - Trocas de Plantao:**
  - Antecedencia minima de 3 dias uteis para solicitar trocas
  - Prazo de 2 dias uteis para supervisor aprovar/rejeitar
  - Indicadores visuais de prazo proximo/expirado (badges)
  - Campo `dataLimiteSupervisor` calculado automaticamente
- **Classe utilitaria DiaUtilUtil:** Calculos de dias uteis (seg-sex)
- **Novos testes:** DiaUtilUtilTest (26 testes), TrocaPlantaoServiceTest ampliado
- **900+ testes passando**

### Changelog v2.4
- **Modulo Corregedoria completo:** Denuncias, Sindicancias, PADs, Penalidades
- **Auditoria da Corregedoria:** Rastreamento de todas as acoes com historico completo
- **Sistema de Notificacoes:** Notificacoes internas automaticas para eventos
- **Monitoramento de Clima:** Integracao com Windy.com e Open-Meteo API
- **Mapa de Calor:** Visualizacao geografica de ocorrencias
- **Ocorrencias de Escala:** Registro de faltas, atestados, trocas durante turno
- **Historico de Escalas:** Auditoria de todas as alteracoes em escalas
- **Sidebar Operacional:** Reorganizacao do menu lateral
- **900+ testes passando**
- **Novos models:** AuditoriaCorregedoria, Notificacao, EscalaHistorico, EscalaOcorrencia
- **Novos enums:** TipoNotificacao, TipoOcorrencia, TipoAlteracaoEscala, TipoEntidadeAuditoria, TipoAcaoAuditoria

### Changelog v2.3
- **Novos testes de controller:** LoginController, UsuarioController, EscalaController
- **Refatoracao backend:** @RequiredArgsConstructor em todos os controllers/services
- **@Transactional(readOnly=true):** Adicionado em queries de leitura
- **@Index em entidades:** Talao, Escala, Gcm, Denuncia, PAD, Sindicancia
- **Logging estruturado:** Substituido System.out por @Slf4j
- **FetchType.LAZY:** Corrigido em Natureza.java
- **852 testes passando**

### Changelog v2.2
- Rate limiting para login (5 tentativas, bloqueio 15min)
- Validacao de forca de senha (8 chars, maiuscula, minuscula, numero)
- Exportacao de checklist individual com foto
- Correcoes criticas de race condition e transacoes
- Hierarquia de excecoes especificas

---

*Control GCM - Gestao integrada para a Guarda Civil Municipal de Jales*
