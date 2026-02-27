# Control GCM - JavaScript Architecture

Documentacao da arquitetura JavaScript do sistema Control GCM Jales.

---

## Estrutura de Arquivos

```
js/
├── core/
│   ├── namespace.js      # Namespace global MVPGCM
│   ├── utils.js          # Funcoes utilitarias
│   ├── validation.js     # Validacoes (CPF, CNPJ, etc)
│   ├── toast.js          # Notificacoes toast
│   ├── loading.js        # Loading overlay e spinners
│   ├── htmx-config.js    # Configuracao HTMX
│   ├── input-masks.js    # Mascaras de input
│   └── pwa.js            # Gerenciador PWA
├── components/
│   ├── sidebar.js        # Menu lateral
│   ├── filters.js        # Filtros de busca
│   └── modal.js          # Modais dinamicos
└── app.js                # Entry point da aplicacao
```

---

## Ordem de Carregamento

Os scripts sao carregados na seguinte ordem (definida em `layout.html`):

1. `namespace.js` - Cria namespace global
2. `utils.js` - Funcoes utilitarias base
3. `validation.js` - Validacoes
4. `toast.js` - Sistema de notificacoes
5. `loading.js` - Loading states
6. `input-masks.js` - Mascaras de input
7. `htmx-config.js` - Config HTMX
8. `sidebar.js` - Menu lateral
9. `filters.js` - Filtros
10. `modal.js` - Modais
11. `app.js` - Inicializacao
12. `pwa.js` - PWA features

---

## Modulos Core

### namespace.js

Cria o namespace global `MVPGCM` para evitar poluicao do escopo global.

```javascript
// Namespace
window.MVPGCM = {
    version: '2.0.0',
    core: {},        // Modulos core
    components: {},  // Componentes UI
    utils: {},       // Utilitarios
    config: {}       // Configuracoes
};

// Registrar modulo
MVPGCM.register('core', 'Toast', Toast);

// Obter modulo
const toast = MVPGCM.get('core.Toast');
```

### utils.js

Funcoes utilitarias gerais.

```javascript
// Formatacao de data
Utils.formatDate(date, 'date');      // 01/01/2024
Utils.formatDate(date, 'datetime');  // 01/01/2024 14:30
Utils.formatDate(date, 'time');      // 14:30

// Formatacao de moeda
Utils.formatCurrency(1500.50);  // R$ 1.500,50

// Copiar para clipboard
await Utils.copyToClipboard('texto');

// Debounce
const debouncedFn = Utils.debounce(fn, 300);

// Throttle
const throttledFn = Utils.throttle(fn, 100);

// Escape HTML (previne XSS)
Utils.escapeHtml('<script>alert(1)</script>');
```

### validation.js

Validacoes de documentos brasileiros.

```javascript
// Validar CPF
Validation.validarCPF('123.456.789-09');  // true/false

// Validar CNPJ
Validation.validarCNPJ('12.345.678/0001-90');  // true/false

// Validar email
Validation.validarEmail('email@exemplo.com');  // true/false

// Validar telefone
Validation.validarTelefone('(17) 99999-9999');  // true/false

// Validar placa
Validation.validarPlaca('ABC1234');   // true (antiga)
Validation.validarPlaca('ABC1D23');   // true (Mercosul)

// Validar formulario inteiro
const isValid = Validation.validarFormulario(formElement);
```

### toast.js

Sistema de notificacoes toast.

```javascript
// Tipos de toast
Toast.success('Salvo com sucesso!');
Toast.error('Erro ao salvar');
Toast.warning('Atencao!');
Toast.info('Informacao');

// Com opcoes
Toast.show('Mensagem', 'success', {
    duration: 5000,    // Duracao em ms (default: 4000)
    position: 'top'    // 'top' ou 'bottom' (default: 'top')
});
```

### loading.js

Loading overlay e estados de carregamento.

```javascript
// Overlay global
Loading.show();
Loading.hide();

// Loading em botao
Loading.buttonStart(buttonElement);
Loading.buttonStop(buttonElement);

// Com mensagem
Loading.show('Processando...');
```

### input-masks.js

Mascaras automaticas para inputs.

```html
<!-- No HTML -->
<input data-mask="cpf" />
<input data-mask="cnpj" />
<input data-mask="cpf-cnpj" />
<input data-mask="telefone" />
<input data-mask="cep" />
<input data-mask="data" />
<input data-mask="placa" />
<input data-mask="dinheiro" />
<input data-mask="numero" />
```

```javascript
// Aplicar mascaras programaticamente
InputMasks.init(container);

// Aplicar mascara especifica
InputMasks.applyMask(input, InputMasks.cpfMask);

// Mascaras disponiveis
InputMasks.cpfMask('12345678909');      // 123.456.789-09
InputMasks.cnpjMask('12345678000190');  // 12.345.678/0001-90
InputMasks.telefoneMask('17999999999'); // (17) 99999-9999
InputMasks.cepMask('15700000');         // 15700-000
InputMasks.dataMask('01012024');        // 01/01/2024
InputMasks.placaMask('ABC1234');        // ABC-1234
InputMasks.dinheiroMask('15000');       // R$ 150,00
```

### htmx-config.js

Configuracao global do HTMX.

```javascript
// Inicializar
HTMXConfig.init();

// Reinicializar componentes apos HTMX swap
HTMXConfig.reinitializeComponents(container);
```

Eventos HTMX configurados:
- `htmx:beforeRequest` - Mostra loading
- `htmx:afterRequest` - Esconde loading
- `htmx:responseError` - Mostra toast de erro
- `htmx:afterSwap` - Reinicializa componentes

### pwa.js

Gerenciador de recursos PWA.

```javascript
// Verificar se esta instalado
PWA.isInstalled();  // true/false

// Verificar suporte
PWA.isSupported();  // true/false

// Verificar conexao
PWA.isOnline();  // true/false

// Exibir prompt de instalacao
PWA.promptInstall();

// Aplicar atualizacao
PWA.applyUpdate();

// Monitorar mudancas de conexao
PWA.onConnectionChange((isOnline) => {
    console.log(isOnline ? 'Online' : 'Offline');
});
```

---

## Componentes

### sidebar.js

Gerencia o menu lateral.

```javascript
// Toggle sidebar
Sidebar.toggleSidebar();

// Abrir/fechar
Sidebar.openSidebar();
Sidebar.closeSidebar();

// Toggle submenu
Sidebar.toggleSubmenu(element);
```

### filters.js

Gerencia filtros de busca.

```javascript
// Inicializar filtros
Filters.init(container);

// Aplicar filtros
Filters.applyFilters(formElement);

// Limpar filtros
Filters.clearFilters(formElement);
```

### modal.js

Modais dinamicos carregados via HTMX.

```javascript
// Abrir modal
DynamicModal.show();

// Fechar modal
DynamicModal.hide();

// Abrir modal com conteudo HTMX
// Use atributos hx-get/hx-target
<button hx-get="/modal/conteudo" hx-target="#modal-content">
    Abrir
</button>
```

---

## App.js

Entry point que coordena inicializacao.

```javascript
// Inicializacao automatica no DOMContentLoaded
// ou manualmente:
App.init();

// Reinicializar componentes em container especifico
// (util apos HTMX swaps ou conteudo dinamico)
App.reinitialize(container);
```

---

## Integracao HTMX

O sistema usa HTMX para interacoes dinamicas. Configuracoes importantes:

### Atributos HTMX Comuns

```html
<!-- GET com swap -->
<button hx-get="/api/dados"
        hx-target="#resultado"
        hx-swap="innerHTML">
    Carregar
</button>

<!-- POST de formulario -->
<form hx-post="/api/salvar"
      hx-target="#feedback"
      hx-swap="innerHTML">
    ...
</form>

<!-- Com indicador de loading -->
<button hx-get="/api/dados"
        hx-indicator="#spinner">
    Carregar
</button>
<span id="spinner" class="htmx-indicator">
    Carregando...
</span>
```

### Headers de Resposta

O servidor pode enviar headers para controlar comportamento:

```
HX-Trigger: toast-success
HX-Redirect: /pagina
HX-Refresh: true
```

---

## Boas Praticas

### Evitar Vazamento de Memoria

```javascript
// Verificar se listener ja foi adicionado
if (element.dataset.initialized) return;
element.dataset.initialized = 'true';
element.addEventListener('click', handler);
```

### Usar Delegacao de Eventos

```javascript
// Bom - delegacao
document.addEventListener('click', (e) => {
    const btn = e.target.closest('.btn-action');
    if (btn) handleAction(btn);
});

// Evitar - listeners em cada elemento
document.querySelectorAll('.btn-action').forEach(btn => {
    btn.addEventListener('click', handleAction);
});
```

### Reinicializar Apos HTMX

```javascript
// Apos carregar conteudo dinamico
document.body.addEventListener('htmx:afterSwap', (e) => {
    HTMXConfig.reinitializeComponents(e.detail.target);
});
```

---

## Debug

Ativar modo debug:

```javascript
MVPGCM.config.debug = true;
```

Logs aparecerao no console com prefixo `[MVPGCM]`.
