c# Control GCM - Progressive Web App (PWA)

Documentacao da implementacao PWA do sistema Control GCM Jales.

---

## Visao Geral

O Control GCM e uma Progressive Web App (PWA) que oferece:

- **Instalacao:** Pode ser instalado no dispositivo como app nativo
- **Offline:** Funciona offline com cache de assets
- **Atualizacao:** Detecta e notifica sobre novas versoes
- **Responsivo:** Adapta-se a qualquer tamanho de tela

---

## Arquitetura

```
static/
├── sw.js                 # Service Worker
├── manifest.json         # Web App Manifest
├── offline.html          # Pagina offline fallback
├── js/core/pwa.js        # Gerenciador PWA
├── css/components/_pwa.css # Estilos PWA
└── images/
    ├── icon-192x192.png  # Icone pequeno
    └── icon-512x512.png  # Icone grande
```

---

## Service Worker (sw.js)

### Versionamento

```javascript
const APP_VERSION = '2.1.0';
const CACHE_NAME = `control-gcm-v${APP_VERSION}`;
const CACHE_DATA = `control-gcm-data-v${APP_VERSION}`;
```

Incrementar `APP_VERSION` a cada deploy para forcar atualizacao do cache.

### Estrategias de Cache

| Tipo de Recurso | Estrategia | Descricao |
|-----------------|------------|-----------|
| Assets estaticos | Cache First | CSS, JS, imagens - busca no cache primeiro |
| Paginas HTML | Network First | Tenta rede, fallback para cache |
| Requisicoes HTMX | Network First | Com fallback de fragmento de erro |
| API | Network Only | Dados sempre frescos da rede |

### Precache

Assets cacheados na instalacao:

```javascript
const PRECACHE_ASSETS = [
    '/',
    '/css/style-modular.css',
    '/js/app.js',
    '/js/core/namespace.js',
    '/js/core/utils.js',
    '/js/core/validation.js',
    '/js/core/toast.js',
    '/js/core/loading.js',
    '/js/core/htmx-config.js',
    '/js/core/input-masks.js',
    '/js/core/pwa.js',
    '/js/components/sidebar.js',
    '/js/components/filters.js',
    '/js/components/modal.js',
    '/manifest.json',
    '/images/icon-192x192.png',
    '/images/icon-512x512.png',
    '/offline.html'
];
```

### Ciclo de Vida

1. **Install:** Cacheia assets essenciais
2. **Activate:** Remove caches antigos
3. **Fetch:** Intercepta requisicoes e aplica estrategias

---

## Gerenciador PWA (pwa.js)

### Funcionalidades

```javascript
// Verificar status
PWA.isInstalled();   // Se esta em modo standalone
PWA.isSupported();   // Se navegador suporta PWA
PWA.isOnline();      // Se esta conectado

// Instalacao
PWA.promptInstall(); // Exibe prompt de instalacao

// Atualizacao
PWA.applyUpdate();   // Recarrega com nova versao
PWA.dismissUpdate(); // Fecha notificacao

// Monitorar conexao
PWA.onConnectionChange(callback);
```

### Fluxo de Instalacao

1. Navegador dispara evento `beforeinstallprompt`
2. `pwa.js` captura e armazena o evento
3. Botao "Instalar App" aparece na sidebar
4. Usuario clica, prompt nativo e exibido
5. Apos instalacao, evento `appinstalled` e disparado

### Fluxo de Atualizacao

1. Service Worker detecta nova versao
2. Evento `updatefound` e disparado
3. Banner "Nova versao disponivel" aparece
4. Usuario clica em "Atualizar"
5. Pagina recarrega com nova versao

---

## Web App Manifest (manifest.json)

```json
{
    "name": "Control GCM - Jales",
    "short_name": "Control GCM",
    "description": "Sistema de Controle da Guarda Civil Municipal",
    "start_url": "/",
    "display": "standalone",
    "background_color": "#0A1628",
    "theme_color": "#1e3a5f",
    "icons": [
        {
            "src": "/images/icon-192x192.png",
            "sizes": "192x192",
            "type": "image/png"
        },
        {
            "src": "/images/icon-512x512.png",
            "sizes": "512x512",
            "type": "image/png"
        }
    ]
}
```

---

## Componentes UI

### Banner de Atualizacao

Aparece automaticamente quando nova versao e detectada.

```html
<div class="pwa-update-banner visible">
    <div class="pwa-update-content">
        <i class="fas fa-sync-alt"></i>
        <span>Nova versao disponivel</span>
    </div>
    <div class="pwa-update-actions">
        <button onclick="PWA.applyUpdate()">Atualizar</button>
        <button onclick="PWA.dismissUpdate()">X</button>
    </div>
</div>
```

### Botao de Instalacao

Aparece na sidebar quando instalacao esta disponivel.

```html
<button class="sidebar-install-btn" onclick="PWA.promptInstall()">
    <i class="fas fa-download"></i>
    Instalar App
</button>
```

### Indicador Offline

Barra no topo da pagina quando offline.

```html
<div class="offline-indicator visible">
    <i class="fas fa-wifi-slash"></i>
    <span>Sem conexao com a internet</span>
</div>
```

---

## Testes

### Testar Instalacao

1. Abra Chrome DevTools > Application > Manifest
2. Verifique se manifest esta correto
3. Clique em "Add to homescreen" para simular

### Testar Offline

1. Chrome DevTools > Application > Service Workers
2. Marque "Offline"
3. Navegue pelo app
4. Verifique se pagina offline aparece

### Testar Atualizacao

1. Modifique `APP_VERSION` no sw.js
2. Chrome DevTools > Application > Service Workers
3. Clique "Update" ou recarregue a pagina
4. Banner de atualizacao deve aparecer

### Lighthouse PWA Audit

1. Chrome DevTools > Lighthouse
2. Selecione "Progressive Web App"
3. Execute auditoria
4. Verifique pontuacao e correcoes sugeridas

---

## Troubleshooting

### Service Worker nao atualiza

```javascript
// Forcar atualizacao no DevTools:
// Application > Service Workers > Update

// Ou via codigo:
navigator.serviceWorker.getRegistration().then(reg => {
    reg.update();
});
```

### Cache desatualizado

```javascript
// Limpar todos os caches:
caches.keys().then(names => {
    names.forEach(name => caches.delete(name));
});
```

### Botao de instalacao nao aparece

Criterios para `beforeinstallprompt`:
- HTTPS (ou localhost)
- Manifest valido
- Service Worker registrado
- Usuario nao instalou recentemente
- Alguma interacao com a pagina

### Erro "Failed to register ServiceWorker"

Verificar:
- Arquivo `sw.js` esta na raiz `/static/`
- Nao ha erros de sintaxe no sw.js
- HTTPS esta habilitado (producao)

---

## Melhorias Futuras

### Background Sync

Sincronizar dados quando conexao voltar:

```javascript
// No sw.js
self.addEventListener('sync', event => {
    if (event.tag === 'sync-taloes') {
        event.waitUntil(syncPendingTaloes());
    }
});

// No app
navigator.serviceWorker.ready.then(reg => {
    reg.sync.register('sync-taloes');
});
```

### Push Notifications

Notificacoes push do servidor:

```javascript
// Solicitar permissao
Notification.requestPermission();

// Registrar push
registration.pushManager.subscribe({
    userVisibleOnly: true,
    applicationServerKey: vapidPublicKey
});
```

### IndexedDB para Dados Offline

Armazenar dados localmente:

```javascript
// Usar idb-keyval ou similar
import { set, get } from 'idb-keyval';

await set('taloes-pendentes', dados);
const pendentes = await get('taloes-pendentes');
```

---

## Checklist de Deploy

- [ ] Incrementar `APP_VERSION` no sw.js
- [ ] Testar offline localmente
- [ ] Verificar manifest.json
- [ ] Testar em dispositivo movel
- [ ] Executar Lighthouse audit
- [ ] Verificar HTTPS em producao
