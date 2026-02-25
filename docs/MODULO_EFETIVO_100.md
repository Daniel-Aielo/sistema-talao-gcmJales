# Modulo Efetivo - Roadmap para 100%

Este documento descreve todas as melhorias necessarias para deixar o modulo Efetivo completamente operacional, baseado nas diretrizes do Control GCM e na Lei 13.022/2014.

---

## Status Atual

### Implementado

| Funcionalidade | Status | Arquivos Principais |
|----------------|--------|---------------------|
| Cadastro de GCMs | ✅ Completo | `GcmController.java`, `GcmService.java` |
| Situacao funcional | ✅ Completo | `SituacaoGcm.java`, `GcmHistoricoSituacao.java` |
| Alertas de vencimento | ✅ Completo | `AlertaService.java` |
| Escalas de servico | ✅ Completo | `EscalaController.java`, `EscalaService.java` |
| Turnos e regimes | ✅ Completo | `TurnoController.java`, `TurnoService.java` |
| Trocas de plantao | ✅ Completo | `TrocaPlantaoController.java`, `TrocaPlantaoService.java` |
| Banco de horas | ✅ Completo | `BancoHorasController.java`, `BancoHorasService.java` |
| Dashboard "Efetivo Hoje" | ✅ Completo | `EfetivoController.java`, `/efetivo/hoje.html` |
| Sistema de notificacoes | ✅ Completo | `NotificacaoController.java`, `NotificacaoService.java` |
| Historico de alteracoes (Escalas) | ✅ Completo | `EscalaHistoricoService.java` |
| Paginacao e filtros (Trocas) | ✅ Completo | `TrocaPlantaoRepository.java` |
| Exportacao PDF/Excel (GCMs) | ✅ Completo | `RelatorioService.java` |

---

## Melhorias Pendentes

### 🔴 Critico - Bloqueia operacao ou gera risco legal

#### 1. Validacao de Conflitos nas Escalas

**Artigo base:** Lei 13.022/2014, Art. 14-15 (requisitos de capacitacao e porte)

O sistema DEVE barrar automaticamente:

| Validacao | Descricao | Implementacao |
|-----------|-----------|---------------|
| Dupla escala | GCM escalado em dois turnos no mesmo dia | Query no `EscalaItemRepository` |
| Situacao indisponivel | GCM em ferias/licenca/suspenso sendo escalado | Verificar `GcmHistoricoSituacao` |
| Efetivo minimo | Turno com menos agentes que o minimo definido | Campo `minimoEfetivo` em `Turno.java` |
| Descanso minimo | Violacao das 11h de descanso entre jornadas | Calcular intervalo entre escalas |
| CNH vencida | GCM com CNH vencida escalado como motorista | Verificar `Gcm.cnhValidade` |
| Porte vencido | GCM com porte vencido em servico armado | Verificar `Gcm.porteValidade` |

**Arquivos a modificar:**
- `EscalaService.java` - adicionar metodo `validarConflitos()`
- `EscalaController.java` - chamar validacao antes de salvar
- `EscalaItemRepository.java` - queries de verificacao

**Estimativa de complexidade:** Media

---

### 🟡 Importante - Melhoria significativa na eficiencia

#### 2. Historico de Capacitacoes

**Artigo base:** Lei 13.022/2014, Art. 15-16 (capacitacao comprovada periodicamente)

Criar entidade para registrar cursos e treinamentos obrigatorios:

```
Capacitacao
├── id: Long
├── gcm: Gcm
├── tipo: TipoCapacitacao (TIRO, DEFESA_PESSOAL, TRANSITO, PRIMEIROS_SOCORROS, etc)
├── nome: String (nome do curso)
├── cargaHoraria: Integer
├── dataRealizacao: LocalDate
├── dataValidade: LocalDate
├── instituicao: String
├── certificado: String (path do anexo)
├── observacoes: String
└── auditoria (createdAt, updatedAt, createdBy)
```

**Funcionalidades:**
- CRUD de capacitacoes por GCM
- Alerta automatico quando capacitacao obrigatoria estiver vencendo (30/15/7 dias)
- Relatorio de GCMs com capacitacoes em dia vs. vencidas
- Indicador no dashboard: "X% do efetivo com capacitacoes em dia"
- Integracao com validacao de escala (ex: tiro vencido = nao pode portar arma)

**Arquivos a criar:**
- `model/Capacitacao.java`
- `model/TipoCapacitacao.java`
- `repository/CapacitacaoRepository.java`
- `service/CapacitacaoService.java`
- `controller/CapacitacaoController.java`
- `templates/efetivo/capacitacoes/lista.html`
- `templates/efetivo/capacitacoes/form.html`

**Estimativa de complexidade:** Media

---

#### 3. Ficha Disciplinar

**Artigo base:** Lei 13.022/2014, Art. 4 (principios de conduta)

Registrar elogios e punicoes vinculados ao GCM:

```
RegistroDisciplinar
├── id: Long
├── gcm: Gcm
├── tipo: TipoRegistro (ELOGIO, ADVERTENCIA, SUSPENSAO, PAD_INSTAURADO, PAD_ARQUIVADO)
├── data: LocalDate
├── motivo: String
├── documentoReferencia: String (numero do documento/portaria)
├── diasSuspensao: Integer (se aplicavel)
├── observacoes: String
├── anexo: String (path)
└── registradoPor: Usuario
```

**Funcionalidades:**
- CRUD de registros disciplinares (acesso restrito a Comandante/Corregedor)
- Linha do tempo disciplinar na ficha do GCM
- Historico limpo como requisito para promocao
- Indicador: total de elogios vs. advertencias por periodo

**Arquivos a criar:**
- `model/RegistroDisciplinar.java`
- `model/TipoRegistro.java`
- `repository/RegistroDisciplinarRepository.java`
- `service/RegistroDisciplinarService.java`
- `controller/FichaDisciplinarController.java`
- `templates/efetivo/agentes/ficha-disciplinar.html`

**Estimativa de complexidade:** Media

---

#### 4. Indicadores Individuais por GCM

Dashboard personalizado por GCM mostrando:

| Indicador | Fonte de dados |
|-----------|----------------|
| Total de ocorrencias atendidas (mes/ano) | `TalaoGuarnicao` |
| Tipos de ocorrencia mais frequentes | `TalaoGuarnicao` + `Natureza` |
| Horas trabalhadas no mes | `EscalaItem` |
| Trocas realizadas/solicitadas | `TrocaPlantao` |
| Saldo banco de horas | `BancoHoras` |
| Capacitacoes em dia | `Capacitacao` |
| Proximos vencimentos | `Gcm` (CNH, porte, etc) |

**Funcionalidades:**
- Pagina `/efetivo/agentes/{id}/indicadores`
- Graficos de evolucao mensal
- Comparativo com media do turno
- Export para PDF (ficha individual)

**Arquivos a criar/modificar:**
- `GcmService.java` - metodo `getIndicadoresIndividuais()`
- `templates/efetivo/agentes/indicadores.html`

**Estimativa de complexidade:** Media

---

#### 5. Contadores em Tempo Real na Edicao de Escala

Ao editar a escala, exibir em tempo real via JavaScript:

| Contador | Visualizacao |
|----------|--------------|
| Total de agentes por dia | Badge com cor (verde/amarelo/vermelho) |
| Dias abaixo do minimo | Lista de datas em destaque |
| Total servicos/folgas por GCM | Coluna na tabela |
| Horas acumuladas por GCM | Tooltip ou coluna |

**Implementacao:**
- Endpoint AJAX `/efetivo/escalas/{id}/contadores`
- JavaScript para atualizar contadores ao modificar celulas
- Validacao client-side antes de salvar

**Arquivos a modificar:**
- `EscalaController.java` - endpoint de contadores
- `templates/efetivo/escalas/editar.html` - JavaScript

**Estimativa de complexidade:** Media

---

#### 6. Geracao Inteligente de Escalas

A geracao automatica deve considerar:

| Fator | Implementacao |
|-------|---------------|
| Situacao funcional | Nao escalar GCM em ferias/licenca |
| Ferias programadas | Verificar periodo de ferias |
| Licencas vigentes | Verificar licencas ativas |
| Distribuicao de feriados/FDS | Algoritmo de balanceamento |
| Historico de trocas | Limite de trocas por GCM |

**Arquivos a modificar:**
- `EscalaService.java` - metodo `gerarEscala()` aprimorado
- Criar `EscalaGeradorService.java` com logica complexa

**Estimativa de complexidade:** Alta

---

### 🟢 Desejavel - Agrega valor e diferencial

#### 7. Controle de Armamento

**Artigo base:** Lei 13.022/2014, Art. 14 (porte de arma - requisitos)

Entidades:

```
Arma
├── id: Long
├── numeroSerie: String
├── modelo: String
├── calibre: String
├── marca: String
├── situacao: SituacaoArma (ATIVA, MANUTENCAO, RECOLHIDA, EXTRAVIADA)
├── dataAquisicao: LocalDate
├── registroSIGMA: String
└── observacoes: String

CautelamentoArma
├── id: Long
├── arma: Arma
├── gcm: Gcm
├── dataRetirada: LocalDateTime
├── dataDevolucao: LocalDateTime
├── turnoRetirada: Turno
├── municaoRetirada: Integer
├── municaoDevolvida: Integer
├── responsavelEntrega: Usuario
├── responsavelRecebimento: Usuario
└── observacoes: String
```

**Funcionalidades:**
- Cadastro de armas com numero de serie
- Livro de cautela digital (substitui caderno fisico)
- Registro de municao distribuida/devolvida
- Alerta de arma nao devolvida apos turno
- Relatorio para auditoria R-105 (Exercito) e PF
- Integracao: GCM sem porte valido nao pode cautelar arma

**Arquivos a criar:**
- `model/Arma.java`, `model/SituacaoArma.java`
- `model/CautelamentoArma.java`
- `repository/ArmaRepository.java`, `CautelamentoArmaRepository.java`
- `service/ArmamentoService.java`
- `controller/ArmamentoController.java`
- `templates/efetivo/armamento/...`

**Estimativa de complexidade:** Alta

---

#### 8. Prontuario de Saude Ocupacional

```
ExameOcupacional
├── id: Long
├── gcm: Gcm
├── tipo: TipoExame (ASO_ADMISSIONAL, ASO_PERIODICO, ASO_DEMISSIONAL, PSICOTECNICO, APTIDAO_ARMA)
├── dataRealizacao: LocalDate
├── dataValidade: LocalDate
├── resultado: ResultadoExame (APTO, APTO_COM_RESTRICAO, INAPTO)
├── restricoes: String
├── clinica: String
├── anexo: String
└── observacoes: String
```

**Funcionalidades:**
- CRUD de exames por GCM
- Alerta de ASO vencendo
- GCM inapto nao pode ser escalado para servico armado
- Restricoes medicas vissiveis na escala (ex: nao pode dirigir)

**Arquivos a criar:**
- `model/ExameOcupacional.java`, `model/TipoExame.java`, `model/ResultadoExame.java`
- `repository/ExameOcupacionalRepository.java`
- `service/SaudeOcupacionalService.java`
- `controller/SaudeOcupacionalController.java`
- `templates/efetivo/saude/...`

**Estimativa de complexidade:** Media

---

#### 9. Eventos Especiais

```
EventoEspecial
├── id: Long
├── nome: String (ex: "Carnaval 2024", "Reveillon", "Evento Municipal")
├── dataInicio: LocalDate
├── dataFim: LocalDate
├── efetivoExtra: Integer
├── regimeEspecial: String
├── observacoes: String
└── escalas: List<Escala> (vinculo)

ConvocacaoEvento
├── id: Long
├── evento: EventoEspecial
├── gcm: Gcm
├── status: StatusConvocacao (CONVOCADO, ACEITO, RECUSADO, CONFIRMADO)
├── dataConvocacao: LocalDateTime
├── dataResposta: LocalDateTime
├── motivoRecusa: String
└── observacoes: String
```

**Funcionalidades:**
- Cadastro de eventos especiais
- Convocacao de GCMs com aceite/recusa
- Integracao visual na escala (destaque de eventos)
- Notificacao automatica aos convocados

**Estimativa de complexidade:** Media

---

#### 10. Comparativo Mensal de Escalas

Relatorio comparando ultimos 6 meses:

| Metrica | Visualizacao |
|---------|--------------|
| Distribuicao de carga por GCM | Grafico de barras |
| Frequencia de trocas por GCM | Ranking |
| Dias com efetivo critico | Lista de datas |
| Equilibrio de FDS/feriados | Tabela comparativa |
| Horas extras acumuladas | Grafico de evolucao |

**Arquivos a criar:**
- `service/RelatorioEscalaService.java`
- `templates/efetivo/escalas/comparativo.html`

**Estimativa de complexidade:** Media

---

### 💡 Inovacao - Funcionalidade avancada

#### 11. Sugestao Automatica de Substitutos

Quando GCM solicita troca, o sistema sugere substitutos:

| Criterio | Peso |
|----------|------|
| Esta de folga na data | Obrigatorio |
| Tem menos horas no mes | Alto |
| Nao foi substituto recentemente | Medio |
| Banco de horas positivo | Medio |
| Mesmo setor/area | Baixo |

**Status:** Parcialmente implementado em `BancoHorasService.getSugestoesTroca()`

**Pendente:**
- Refinar algoritmo de priorizacao
- Exibir motivo da sugestao no frontend
- Considerar mais criterios

---

## Checklist de Completude

### Escala de Servico

- [x] CRUD completo
- [x] Geracao automatica basica
- [ ] Validacoes de negocio (conflitos)
- [x] Permissoes por perfil
- [x] Filtros e busca
- [x] Exportacao PDF
- [ ] Dashboard/indicadores detalhados
- [x] Alertas automaticos (escala publicada)
- [x] Historico/auditoria
- [x] Responsivo mobile
- [ ] Testes completos
- [ ] Documentacao

### Trocas de Plantao

- [x] CRUD completo
- [x] Workflow de aprovacao
- [x] Permissoes por perfil
- [x] Filtros, busca e paginacao
- [ ] Exportacao PDF
- [x] Integracao com banco de horas
- [x] Notificacoes
- [x] Historico/auditoria
- [x] Responsivo mobile
- [ ] Testes completos

### GCMs (Agentes)

- [x] CRUD completo
- [x] Situacao funcional com historico
- [x] Permissoes por perfil
- [x] Filtros e busca
- [x] Exportacao PDF/Excel
- [ ] Dashboard individual (indicadores)
- [x] Alertas de vencimento
- [ ] Ficha disciplinar
- [ ] Capacitacoes
- [x] Responsivo mobile
- [ ] Testes completos

---

## Ordem de Implementacao Sugerida

### Fase 1 - Critico (Seguranca Operacional)

1. Validacao de conflitos nas escalas
2. Integracao de alertas de vencimento com geracao de escala

### Fase 2 - Capacitacoes e Compliance

3. Historico de capacitacoes
4. Prontuario de saude ocupacional
5. Controle de armamento (livro de cautela)

### Fase 3 - Gestao de Pessoas

6. Ficha disciplinar
7. Indicadores individuais por GCM
8. Contadores em tempo real (edicao de escala)

### Fase 4 - Eventos e Inteligencia

9. Eventos especiais
10. Geracao inteligente de escalas
11. Comparativo mensal

---

## Integracao com Outros Modulos

| Modulo | Integracao Necessaria |
|--------|----------------------|
| Taloes | Contar ocorrencias por GCM para indicadores |
| Frota | Verificar CNH valida para escalar como motorista |
| Corregedoria | Vincular processos a ficha disciplinar |
| Rondas (futuro) | Associar pontos de ronda a turnos/equipes |

---

## Metricas de Sucesso

O modulo estara 100% quando:

1. **Zero conflitos de escala** - Sistema barra automaticamente todas as situacoes invalidas
2. **100% de capacitacoes rastreadas** - Historico completo e alertas funcionando
3. **Livro de cautela digital** - Substitui completamente o caderno fisico
4. **Indicadores individuais** - Todo GCM consegue ver seu historico
5. **Ficha disciplinar completa** - Elogios e punicoes registrados
6. **Compliance legal** - Todas as exigencias da Lei 13.022 atendidas

---

*Documento gerado em: Fevereiro 2026*
*Baseado em: consultor.md (Control GCM - Skill de Melhorias Operacionais)*
