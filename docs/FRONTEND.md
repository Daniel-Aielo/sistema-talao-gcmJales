# Documentacao do Front-End - Control GCM

Sistema de interface focado em uso mobile (90% dos agentes usam celular).

**Stack:** Spring Boot + Thymeleaf + HTMX + CSS puro (sem frameworks)

---

## Estrutura de Arquivos

```
src/main/resources/
├── static/
│   ├── css/
│   │   ├── style.css              # CSS principal (variaveis, componentes base)
│   │   ├── mobile.css             # CSS mobile-first e PWA
│   │   ├── fixes.css              # Correcoes e overrides
│   │   └── components/            # CSS modular por componente
│   │       ├── _alerts-sidebar.css
│   │       ├── _badges.css
│   │       ├── _buttons.css
│   │       ├── _extras.css
│   │       ├── _forms.css
│   │       ├── _skeleton.css
│   │       ├── _tables.css
│   │       └── _toasts.css1
│   ├── js/
│   │   ├── app.js                 # Entry point principal
│   │   ├── core/                  # Modulos core
│   │   │   ├── utils.js           # Utilitarios gerais
│   │   │   ├── toast.js           # Sistema de notificacoes
│   │   │   ├── loading.js         # Indicadores de carregamento
│   │   │   ├── htmx-config.js     # Configuracao HTMX
│   │   │   ├── input-masks.js     # Mascaras de input
│   │   │   └── validation.js      # Validacao de formularios
│   │   └── components/            # Componentes JS
│   │       ├── sidebar.js         # Menu lateral
│   │       ├── filters.js         # Sistema de filtros
│   │       └── modal.js           # Modais
│   ├── images/                    # Icones e imagens
│   ├── manifest.json              # PWA manifest
│   ├── sw.js                      # Service Worker
│   └── offline.html               # Pagina offline
└── templates/
    ├── fragments/
    │   ├── layout.html            # Layout base (head, header, footer)
    │   └── skeletons.html         # Loading skeletons
    └── [modulos]/                 # Templates por modulo
```

---

## Variaveis CSS

Definidas em `style.css`:

```css
:root {
    /* Cores Primarias */
    --primary-50: #EEF2FF;
    --primary-100: #E0E7FF;
    --primary-600: #24375F;    /* Cor principal */
    --primary-700: #1E3A5F;
    --primary-800: #1A2D4D;
    --primary-900: #0F172A;

    /* Cores de Status */
    --status-green: #16A34A;
    --status-yellow: #CA8A04;
    --status-red: #DC2626;
    --status-blue: #2563EB;
    --status-orange: #EA580C;

    /* Backgrounds de Status */
    --status-green-bg: #DCFCE7;
    --status-yellow-bg: #FEF9C3;
    --status-red-bg: #FEE2E2;
    --status-blue-bg: #DBEAFE;

    /* Cinzas */
    --gray-50 a --gray-900

    /* Espacamentos */
    --spacing-xs: 0.25rem;
    --spacing-sm: 0.5rem;
    --spacing-md: 1rem;
    --spacing-lg: 1.5rem;
    --spacing-xl: 2rem;

    /* Border Radius */
    --radius-sm: 4px;
    --radius-md: 8px;
    --radius-lg: 12px;
    --radius-full: 9999px;

    /* Sombras */
    --shadow-sm: 0 1px 2px rgba(0,0,0,0.05);
    --shadow-md: 0 4px 6px rgba(0,0,0,0.1);
    --shadow-lg: 0 10px 15px rgba(0,0,0,0.1);

    /* Transicoes */
    --transition-fast: 150ms ease;
    --transition-normal: 200ms ease;
}
```

---

## Componentes CSS

### Botoes

```html
<!-- Botao primario -->
<button class="btn btn-primary">Salvar</button>

<!-- Botao secundario -->
<button class="btn btn-outline">Cancelar</button>

<!-- Botao de perigo -->
<button class="btn btn-danger">Excluir</button>

<!-- Botao pequeno -->
<button class="btn btn-sm">Pequeno</button>

<!-- Botao com icone -->
<button class="btn btn-primary">
    <i class="fas fa-plus"></i> Novo
</button>

<!-- Botao loading -->
<button class="btn btn-primary btn-loading" disabled>
    Salvando...
</button>
```

### Cards

```html
<div class="card">
    <div class="card-header">
        <h2><i class="fas fa-users"></i> Titulo</h2>
        <a href="/novo" class="btn btn-primary">
            <i class="fas fa-plus"></i> Novo
        </a>
    </div>
    <div class="card-body">
        Conteudo
    </div>
</div>
```

### Tabelas Responsivas

```html
<div class="table-responsive">
    <table class="table responsive-table">
        <thead>
            <tr>
                <th>Coluna 1</th>
                <th>Coluna 2</th>
                <th>Acoes</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td data-label="Coluna 1">Valor 1</td>
                <td data-label="Coluna 2">Valor 2</td>
                <td data-label="Acoes" class="actions">
                    <a href="#" class="btn-action"><i class="fas fa-eye"></i></a>
                    <a href="#" class="btn-action"><i class="fas fa-edit"></i></a>
                </td>
            </tr>
        </tbody>
    </table>
</div>
```

**Importante:** O atributo `data-label` e usado em mobile para mostrar o nome da coluna.

### Badges e Status

```html
<!-- Badge simples -->
<span class="badge">Default</span>
<span class="badge badge-success">Sucesso</span>
<span class="badge badge-warning">Alerta</span>
<span class="badge badge-danger">Erro</span>

<!-- Status badge -->
<span class="status-badge status-aberto">
    <i class="fas fa-clock"></i> Aberto
</span>
<span class="status-badge status-fechado">
    <i class="fas fa-check"></i> Fechado
</span>
```

### Formularios

```html
<form class="form">
    <div class="form-row">
        <div class="form-group">
            <label>Nome</label>
            <input type="text" class="form-control" required>
        </div>
        <div class="form-group">
            <label>Email</label>
            <input type="email" class="form-control">
        </div>
    </div>
    <div class="form-actions">
        <button type="submit" class="btn btn-primary">Salvar</button>
        <a href="/voltar" class="btn btn-outline">Cancelar</a>
    </div>
</form>
```

### Alertas

```html
<div class="alert alert-success">
    <i class="fas fa-check-circle"></i>
    Operacao realizada com sucesso!
</div>

<div class="alert alert-danger">
    <i class="fas fa-exclamation-circle"></i>
    Erro ao processar requisicao.
</div>

<div class="alert alert-warning">
    <i class="fas fa-exclamation-triangle"></i>
    Atencao: verificar dados.
</div>
```

### Paginacao

```html
<nav class="pagination-container">
    <div class="pagination-info">
        Mostrando 1 - 15 de 100 registros
    </div>
    <div class="pagination">
        <a href="?page=0" class="page-link">&laquo; Anterior</a>
        <a href="?page=0" class="page-link active">1</a>
        <a href="?page=1" class="page-link">2</a>
        <a href="?page=2" class="page-link">3</a>
        <a href="?page=1" class="page-link">Proximo &raquo;</a>
    </div>
</nav>
```

### FAB (Floating Action Button)

```html
<!-- Aparece apenas em mobile -->
<a href="/novo" class="fab" title="Novo Item">
    <i class="fas fa-plus"></i>
</a>

<!-- FAB com label -->
<a href="/novo" class="fab fab-extended">
    <i class="fas fa-plus"></i>
    <span>Novo</span>
</a>
```

### Filtros

```html
<div class="filters-wrapper">
    <button type="button" class="filters-toggle">
        <i class="fas fa-filter"></i>
        <span>Filtros</span>
        <span class="filters-count">0</span>
        <i class="fas fa-chevron-down chevron"></i>
    </button>
    <div class="filters-content">
        <form class="filtros-form">
            <div class="filtros-row">
                <div class="filtro-group">
                    <label>Campo</label>
                    <select class="form-control">...</select>
                </div>
                <div class="filtro-actions">
                    <button type="submit" class="btn btn-primary btn-sm">Filtrar</button>
                    <a href="/limpar" class="btn btn-sm">Limpar</a>
                </div>
            </div>
        </form>
    </div>
</div>
```

---

## HTMX

O sistema usa HTMX para requisicoes AJAX sem escrever JavaScript.

### Configuracao

O token CSRF e adicionado automaticamente via `htmx-config.js`.

### Exemplos de Uso

```html
<!-- Busca com live search -->
<input type="text"
       name="busca"
       hx-get="/talao"
       hx-trigger="input changed delay:300ms"
       hx-target="#table-container"
       hx-swap="outerHTML"
       hx-push-url="true">

<!-- Paginacao AJAX -->
<a href="/talao?page=2"
   class="page-link"
   th:hx-get="@{/talao(page=2)}"
   hx-target="#table-container"
   hx-swap="outerHTML"
   hx-push-url="true">2</a>

<!-- Delete com confirmacao -->
<button hx-delete="/item/123"
        hx-confirm="Tem certeza?"
        hx-target="#row-123"
        hx-swap="outerHTML">
    Excluir
</button>

<!-- Formulario AJAX -->
<form hx-post="/salvar"
      hx-target="#resultado"
      hx-swap="innerHTML">
    ...
</form>
```

### Atributos Importantes

| Atributo | Descricao |
|----------|-----------|
| `hx-get` | Faz GET para URL |
| `hx-post` | Faz POST para URL |
| `hx-delete` | Faz DELETE para URL |
| `hx-target` | Seletor do elemento a atualizar |
| `hx-swap` | Como inserir (innerHTML, outerHTML, beforeend, etc) |
| `hx-trigger` | Evento que dispara (click, change, input, etc) |
| `hx-push-url` | Atualiza URL do navegador |
| `hx-confirm` | Mostra confirmacao antes |
| `hx-indicator` | Elemento de loading a mostrar |

### Indicador de Loading

```html
<span class="htmx-indicator">
    <i class="fas fa-spinner fa-spin"></i>
</span>
```

---

## JavaScript

### Toast (Notificacoes)

```javascript
// Sucesso
Toast.success('Salvo com sucesso!');

// Erro
Toast.error('Erro ao salvar.');

// Alerta
Toast.warning('Atencao!');

// Info
Toast.info('Informacao importante.');

// Customizado
Toast.show({
    message: 'Mensagem',
    type: 'success',
    title: 'Titulo',
    duration: 5000
});
```

### Loading

```javascript
// Overlay de loading
Loading.show('Carregando...');
Loading.hide();

// Barra de progresso no topo
Loading.showBar();
Loading.hideBar();

// Loading em botao
Loading.buttonStart(btnElement);
Loading.buttonStop(btnElement);
```

### Utils

```javascript
// Copiar para clipboard
await Utils.copyToClipboard('texto');

// Formatar data
Utils.formatDate(new Date()); // "26/02/2026"

// Formatar moeda
Utils.formatCurrency(1234.56); // "R$ 1.234,56"

// Debounce
const debouncedFn = Utils.debounce(fn, 300);
```

### Input Masks

```html
<!-- Mascaras automaticas via data-attributes -->
<input type="text" data-mask="cpf">      <!-- 000.000.000-00 -->
<input type="text" data-mask="cnpj">     <!-- 00.000.000/0000-00 -->
<input type="text" data-mask="phone">    <!-- (00) 00000-0000 -->
<input type="text" data-mask="cep">      <!-- 00000-000 -->
<input type="text" data-mask="date">     <!-- 00/00/0000 -->
<input type="text" data-mask="time">     <!-- 00:00 -->
<input type="text" data-mask="money">    <!-- R$ 0.000,00 -->
<input type="text" data-mask="placa">    <!-- AAA-0000 ou AAA0A00 -->
```

---

## Mobile-First

### Breakpoints

```css
/* Mobile (default) */
.elemento { ... }

/* Tablet */
@media (min-width: 768px) { ... }

/* Desktop */
@media (min-width: 1024px) { ... }

/* Desktop grande */
@media (min-width: 1280px) { ... }
```

### Tabelas em Mobile

Em telas < 768px, tabelas com classe `responsive-table` se transformam em cards:

- `<thead>` fica escondido
- Cada `<tr>` vira um card
- `data-label` mostra o nome da coluna

### Safe Areas (iPhone)

```css
body {
    padding-top: env(safe-area-inset-top);
    padding-bottom: env(safe-area-inset-bottom);
}
```

---

## PWA

### Manifest

Configurado em `/static/manifest.json` com:
- Nome e icones
- Cores do tema
- Modo standalone

### Service Worker

`/static/sw.js` faz cache de:
- Arquivos CSS/JS
- Fontes
- Imagens

### Instalacao

O navegador oferece instalacao automaticamente quando:
1. Manifest valido
2. Service Worker registrado
3. HTTPS (ou localhost)

---

## Sidebar

### Estrutura

```html
<aside class="sidebar">
    <div class="sidebar-header">
        <i class="fas fa-shield-alt"></i>
        <span>Control GCM</span>
        <button class="sidebar-close">
            <i class="fas fa-chevron-left"></i>
        </button>
    </div>
    <nav class="sidebar-nav">
        <ul>
            <li class="has-submenu">
                <a class="submenu-toggle">
                    <i class="fas fa-chart-line"></i>
                    <span>Menu</span>
                    <i class="fas fa-chevron-down submenu-arrow"></i>
                </a>
                <ul class="submenu">
                    <li><a href="/item">Item</a></li>
                </ul>
            </li>
        </ul>
    </nav>
</aside>
```

### Estados

- `.sidebar.collapsed` - Sidebar minimizada (apenas icones)
- `.has-submenu.open` - Submenu aberto
- `a.active` - Item ativo

### JavaScript

```javascript
// Toggle sidebar
Sidebar.toggle();

// Colapsar
Sidebar.collapse();

// Expandir
Sidebar.expand();
```

---

## Thymeleaf Fragments

### Layout Base

```html
<!-- Importar head -->
<head th:replace="~{fragments/layout :: head('Titulo')}"></head>

<!-- Importar header (sidebar) -->
<div th:replace="~{fragments/layout :: header}"></div>

<!-- Importar footer -->
<div th:replace="~{fragments/layout :: footer}"></div>
```

### Skeletons (Loading)

```html
<!-- Skeleton de tabela -->
<div th:replace="~{fragments/skeletons :: table-skeleton(rows=5, cols=6)}"></div>

<!-- Skeleton de cards -->
<div th:replace="~{fragments/skeletons :: cards-skeleton(count=4)}"></div>
```

---

## Boas Praticas

### Performance

1. Usar `defer` em scripts
2. Minificar CSS/JS em producao
3. Lazy load de imagens
4. Cache com Service Worker

### Acessibilidade

1. Sempre usar `aria-label` em botoes de icone
2. Usar `role` apropriado
3. Contraste minimo 4.5:1
4. Focus visivel em todos elementos interativos

### Seguranca

1. CSRF token em todas requisicoes POST
2. Sanitizar inputs
3. Validar no servidor (nunca confiar no client)

---

## Troubleshooting

### Problema: CSS nao atualiza
**Solucao:** Limpar cache (Ctrl+Shift+R) ou adicionar versao no link:
```html
<link rel="stylesheet" th:href="@{/css/style.css?v=1.0}">
```

### Problema: HTMX nao funciona
**Verificar:**
1. HTMX carregado antes do uso
2. Token CSRF configurado
3. Seletor do `hx-target` existe

### Problema: Paginacao com varios cliques
**Causa:** `hx-get=""` vazio junto com `th:hx-get`
**Solucao:** Remover o `hx-get=""` vazio

### Problema: Elementos sobrepostos
**Verificar:**
1. `z-index` conflitantes
2. `position: fixed/absolute` sem contexto
3. Regras de `min-height/min-width` muito abrangentes

---

## Changelog

### v1.0 - Fevereiro 2026
- Sistema inicial
- Mobile-first CSS
- Integracao HTMX
- PWA basico
