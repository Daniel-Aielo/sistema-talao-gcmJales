# Control GCM - Styleguide CSS

Guia de estilos do sistema Control GCM Jales.

---

## Arquitetura de Arquivos

```
css/
├── base/
│   ├── _variables.css    # Tokens de design (cores, espacamento, tipografia)
│   ├── _reset.css        # Reset e estilos base
│   └── _typography.css   # Tipografia e fontes
├── layout/
│   ├── _sidebar.css      # Menu lateral
│   ├── _topbar.css       # Barra superior
│   └── _main.css         # Area de conteudo principal
├── components/
│   ├── _buttons.css      # Botoes e acoes
│   ├── _cards.css        # Cards e containers
│   ├── _forms.css        # Formularios e inputs
│   ├── _tables.css       # Tabelas de dados
│   ├── _badges.css       # Badges e tags
│   ├── _alerts.css       # Alertas e mensagens
│   ├── _modals.css       # Modais e dialogos
│   ├── _toasts.css       # Notificacoes toast
│   ├── _skeleton.css     # Loading skeletons
│   ├── _kpi.css          # Cards de KPI/metricas
│   ├── _timeline.css     # Linhas do tempo
│   ├── _accordion.css    # Acordeoes/colapsaveis
│   ├── _pagination.css   # Paginacao
│   ├── _profile-card.css # Cards de perfil
│   ├── _pwa.css          # Componentes PWA
│   └── _extras.css       # Componentes diversos
├── pages/
│   ├── _login.css        # Pagina de login
│   ├── _dashboard.css    # Dashboards
│   └── _corregedoria.css # Corregedoria
├── utilities/
│   ├── _spacing.css      # Utilitarios de espacamento
│   ├── _display.css      # Utilitarios de display
│   └── _accessibility.css # Acessibilidade
└── style-modular.css     # Entry point (imports)
```

---

## Tokens de Design

### Cores Primarias

```css
--primary-50:  #E8EFF8    /* Backgrounds muito claros */
--primary-100: #D1DFF1
--primary-200: #A3BFE3
--primary-300: #759FD5
--primary-400: #477FC7
--primary-500: #3366B3    /* Cor principal */
--primary-600: #1E3A5F    /* Header, botoes */
--primary-700: #1A3254
--primary-800: #162949
--primary-900: #0A1628    /* Texto em botoes */
```

### Cores de Status

| Variavel | Cor | Uso |
|----------|-----|-----|
| `--status-green` | #10B981 | Sucesso, ativo, concluido |
| `--status-yellow` | #F59E0B | Atencao, pendente |
| `--status-orange` | #F97316 | Alerta, urgente |
| `--status-red` | #EF4444 | Erro, critico, inativo |
| `--status-blue` | #3B82F6 | Informacao, em andamento |
| `--status-purple` | #8B5CF6 | Especial, premium |

### Cores de Status (Light - para backgrounds)

| Variavel | Cor | Uso |
|----------|-----|-----|
| `--status-green-light` | #BBF7D0 | Background sucesso |
| `--status-yellow-light` | #FEF08A | Background atencao |
| `--status-red-light` | #FECACA | Background erro |
| `--status-blue-light` | #BFDBFE | Background info |
| `--status-orange-light` | #FED7AA | Background alerta |
| `--status-purple-light` | #E1BEE7 | Background especial |

### Escala de Cinza

```css
--gray-50:  #F9FAFB    /* Backgrounds */
--gray-100: #F3F4F6
--gray-200: #E5E7EB    /* Bordas claras */
--gray-300: #D1D5DB    /* Bordas */
--gray-400: #9CA3AF
--gray-500: #6B7280    /* Texto secundario */
--gray-600: #4B5563
--gray-700: #374151    /* Texto principal */
--gray-800: #1F2937
--gray-900: #111827    /* Texto enfatico */
```

---

## Tipografia

### Fontes

- **Texto:** IBM Plex Sans
- **Codigo:** IBM Plex Mono

### Tamanhos

| Variavel | Tamanho | Uso |
|----------|---------|-----|
| `--text-xs` | 12px | Labels pequenos |
| `--text-sm` | 14px | Texto secundario, botoes pequenos |
| `--text-base` | 16px | Texto padrao |
| `--text-lg` | 18px | Titulos de secao |
| `--text-xl` | 20px | Titulos de pagina |
| `--text-2xl` | 24px | Titulos principais |
| `--text-3xl` | 30px | Titulos grandes |

### Pesos

```css
--font-normal:   400
--font-medium:   500
--font-semibold: 600
--font-bold:     700
```

---

## Espacamento

Sistema baseado em multiplos de 4px:

| Variavel | Valor | Uso |
|----------|-------|-----|
| `--spacing-1` | 4px | Gaps minimos |
| `--spacing-2` | 8px | Espacamento interno pequeno |
| `--spacing-3` | 12px | Padding de botoes |
| `--spacing-4` | 16px | Padding padrao |
| `--spacing-5` | 20px | Espacamento medio |
| `--spacing-6` | 24px | Padding de cards |
| `--spacing-8` | 32px | Espacamento de secoes |
| `--spacing-10` | 40px | Margens grandes |
| `--spacing-12` | 48px | Espacamento de layout |

---

## Border Radius

| Variavel | Valor | Uso |
|----------|-------|-----|
| `--radius-sm` | 4px | Badges, tags |
| `--radius-md` | 8px | Botoes, inputs |
| `--radius-lg` | 12px | Cards |
| `--radius-xl` | 16px | Modais |
| `--radius-full` | 9999px | Avatares, pills |

---

## Sombras

```css
--shadow-sm:  0 1px 2px rgba(0,0,0,0.05)
--shadow-md:  0 4px 6px rgba(0,0,0,0.1)
--shadow-lg:  0 10px 15px rgba(0,0,0,0.1)
--shadow-xl:  0 20px 25px rgba(0,0,0,0.15)
```

---

## Componentes

### Botoes

```html
<!-- Primario -->
<button class="btn btn-primary">Salvar</button>

<!-- Secundario -->
<button class="btn btn-secondary">Cancelar</button>

<!-- Sucesso -->
<button class="btn btn-success">Aprovar</button>

<!-- Perigo -->
<button class="btn btn-danger">Excluir</button>

<!-- Outline -->
<button class="btn btn-outline-primary">Ver Mais</button>

<!-- Tamanhos -->
<button class="btn btn-primary btn-sm">Pequeno</button>
<button class="btn btn-primary btn-lg">Grande</button>

<!-- Apenas icone -->
<button class="btn btn-icon btn-primary">
    <i class="fas fa-plus"></i>
</button>

<!-- Loading -->
<button class="btn btn-primary btn-loading">Salvando...</button>
```

### Badges

```html
<span class="badge badge-primary">Novo</span>
<span class="badge badge-success">Ativo</span>
<span class="badge badge-warning">Pendente</span>
<span class="badge badge-danger">Inativo</span>
<span class="badge badge-info">Em Andamento</span>
```

### Cards

```html
<div class="card">
    <div class="card-header">
        <h3 class="card-title">Titulo</h3>
    </div>
    <div class="card-body">
        Conteudo do card
    </div>
    <div class="card-footer">
        <button class="btn btn-primary">Acao</button>
    </div>
</div>
```

### KPI Cards

```html
<div class="kpi-grid">
    <div class="kpi-card">
        <div class="kpi-icon" style="background: var(--status-blue-bg);">
            <i class="fas fa-file-alt"></i>
        </div>
        <div class="kpi-content">
            <span class="kpi-value">156</span>
            <span class="kpi-label">Taloes Hoje</span>
        </div>
    </div>
</div>
```

### Formularios

```html
<div class="form-group">
    <label class="form-label" for="nome">Nome *</label>
    <input type="text" id="nome" class="form-control" required>
    <span class="form-hint">Digite o nome completo</span>
</div>

<!-- Com erro -->
<div class="form-group has-error">
    <label class="form-label">Email</label>
    <input type="email" class="form-control">
    <span class="form-error">Email invalido</span>
</div>

<!-- Select -->
<div class="form-group">
    <label class="form-label">Status</label>
    <select class="form-control">
        <option>Selecione...</option>
    </select>
</div>
```

### Tabelas

```html
<div class="table-container">
    <table class="table">
        <thead>
            <tr>
                <th>Nome</th>
                <th>Status</th>
                <th>Acoes</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td>Joao Silva</td>
                <td><span class="badge badge-success">Ativo</span></td>
                <td>
                    <div class="actions">
                        <button class="btn btn-sm btn-outline">Editar</button>
                    </div>
                </td>
            </tr>
        </tbody>
    </table>
</div>
```

### Alertas

```html
<div class="alert alert-success">
    <i class="fas fa-check-circle"></i>
    Operacao realizada com sucesso!
</div>

<div class="alert alert-danger">
    <i class="fas fa-exclamation-circle"></i>
    Erro ao processar solicitacao.
</div>

<div class="alert alert-warning">
    <i class="fas fa-exclamation-triangle"></i>
    Atencao: verifique os dados.
</div>

<div class="alert alert-info">
    <i class="fas fa-info-circle"></i>
    Informacao importante.
</div>
```

### Empty States

```html
<div class="empty-state">
    <i class="fas fa-inbox"></i>
    <p>Nenhum registro encontrado</p>
    <button class="btn btn-primary">Adicionar Primeiro</button>
</div>
```

### Timeline

```html
<div class="timeline">
    <div class="timeline-item">
        <div class="timeline-marker"></div>
        <div class="timeline-content">
            <div class="timeline-meta">
                <span class="timeline-date">10/01/2024</span>
                <span class="badge badge-info">Em Andamento</span>
            </div>
            <p>Descricao do evento</p>
        </div>
    </div>
</div>
```

---

## Acessibilidade

### Touch Targets

- Minimo 44x44px para elementos interativos (WCAG 2.1)
- Aplicado automaticamente em botoes e links

### Focus Visible

```css
:focus-visible {
    outline: 3px solid var(--status-blue);
    outline-offset: 2px;
}
```

### Skip Link

```html
<a href="#main-content" class="skip-link">
    Pular para o conteudo principal
</a>
```

### Screen Reader Only

```html
<span class="sr-only">Texto apenas para leitores de tela</span>
```

---

## Responsive Breakpoints

| Nome | Largura | Uso |
|------|---------|-----|
| Mobile | < 576px | Telefones |
| Tablet | 576px - 992px | Tablets |
| Desktop | > 992px | Desktops |

```css
/* Mobile first */
.elemento { ... }

/* Tablet */
@media (min-width: 576px) { ... }

/* Desktop */
@media (min-width: 992px) { ... }
```

---

## Convencoes

### Nomenclatura CSS

- **Componentes:** `.card`, `.btn`, `.badge`
- **Modificadores:** `.btn-primary`, `.badge-success`
- **Estados:** `.is-active`, `.has-error`, `.is-loading`
- **Utilitarios:** `.mt-4` (margin-top), `.hidden`

### Ordem de Propriedades

1. Posicionamento (position, top, left, z-index)
2. Display e Box Model (display, width, padding, margin)
3. Tipografia (font, color, text-align)
4. Visual (background, border, box-shadow)
5. Misc (transition, animation, cursor)

### Comentarios

```css
/* ==========================================================================
   SECAO PRINCIPAL
   ========================================================================== */

/* Subsecao
   ---------------------------------------- */

/* Comentario simples */
```
