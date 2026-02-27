// ==========================================================================
// Control GCM - Service Worker
// Cache de assets e suporte offline basico
// ==========================================================================

// Versionamento do cache - INCREMENTAR A CADA DEPLOY
const APP_VERSION = '2.6.0';
const CACHE_NAME = `control-gcm-v${APP_VERSION}`;
const OFFLINE_URL = '/offline.html';

// Assets para cachear imediatamente (install)
const PRECACHE_ASSETS = [
    '/',
    '/offline.html',
    '/manifest.json',
    // CSS Principal
    '/css/style-modular.css',
    '/css/mobile/style-mobile.css',
    // CSS Components (importados pelo style-modular.css)
    '/css/base/_variables.css',
    '/css/base/_reset.css',
    '/css/base/_typography.css',
    '/css/layout/_sidebar.css',
    '/css/layout/_topbar.css',
    '/css/layout/_main.css',
    '/css/components/_buttons.css',
    '/css/components/_cards.css',
    '/css/components/_forms.css',
    '/css/components/_tables.css',
    '/css/components/_badges.css',
    '/css/components/_alerts.css',
    '/css/components/_modals.css',
    '/css/components/_toasts.css',
    '/css/components/_skeleton.css',
    '/css/components/_alerts-sidebar.css',
    '/css/components/_kpi.css',
    '/css/components/_pagination.css',
    // JS Core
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
    // Imagens
    '/images/icon-192x192.png',
    '/images/icon-512x512.png'
];

// ==========================================================================
// INSTALL - Cachear assets essenciais
// ==========================================================================
self.addEventListener('install', (event) => {
    console.log('[SW] Installing Service Worker v' + APP_VERSION);

    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => {
                console.log('[SW] Caching precache assets');
                return Promise.allSettled(
                    PRECACHE_ASSETS.map(url =>
                        cache.add(url).catch(err => console.log('[SW] Failed to cache:', url))
                    )
                );
            })
            .then(() => {
                console.log('[SW] Precache complete');
                return self.skipWaiting();
            })
    );
});

// ==========================================================================
// ACTIVATE - Limpar TODOS os caches antigos
// ==========================================================================
self.addEventListener('activate', (event) => {
    console.log('[SW] Activating Service Worker v' + APP_VERSION);

    event.waitUntil(
        caches.keys()
            .then((cacheNames) => {
                return Promise.all(
                    cacheNames
                        .filter((name) => name !== CACHE_NAME)
                        .map((name) => {
                            console.log('[SW] Deleting old cache:', name);
                            return caches.delete(name);
                        })
                );
            })
            .then(() => {
                console.log('[SW] Claiming clients');
                return self.clients.claim();
            })
    );
});

// ==========================================================================
// FETCH - Estrategia de cache
// ==========================================================================
self.addEventListener('fetch', (event) => {
    const { request } = event;
    const url = new URL(request.url);

    // Ignorar requests nao-GET
    if (request.method !== 'GET') {
        return;
    }

    // Ignorar requests de extensoes do browser
    if (url.protocol === 'chrome-extension:' || url.protocol === 'moz-extension:') {
        return;
    }

    // Estrategia por tipo de recurso
    if (isCSSorJS(url)) {
        // NETWORK FIRST para CSS e JS - sempre busca versao mais recente
        event.respondWith(networkFirst(request));
    } else if (isStaticAsset(url)) {
        // Stale While Revalidate para imagens e fontes
        event.respondWith(staleWhileRevalidate(request));
    } else if (isAPIRequest(url)) {
        // Network Only para API (dados sempre frescos)
        event.respondWith(networkOnly(request));
    } else if (isHTMXRequest(request)) {
        // HTMX requests - Network First com fallback para fragmento de erro
        event.respondWith(networkFirstWithHTMXFallback(request));
    } else if (isPageRequest(request)) {
        // Network First para paginas HTML
        event.respondWith(networkFirstWithOffline(request));
    }
});

// ==========================================================================
// ESTRATEGIAS DE CACHE
// ==========================================================================

// Network First - busca na rede, fallback para cache
async function networkFirst(request) {
    try {
        const networkResponse = await fetch(request);
        if (networkResponse.ok) {
            const cache = await caches.open(CACHE_NAME);
            cache.put(request, networkResponse.clone());
        }
        return networkResponse;
    } catch (error) {
        console.log('[SW] Network failed, trying cache:', request.url);
        const cachedResponse = await caches.match(request);
        if (cachedResponse) {
            return cachedResponse;
        }
        return new Response('Offline', { status: 503 });
    }
}

// Stale While Revalidate - retorna cache imediatamente, atualiza em background
async function staleWhileRevalidate(request) {
    const cache = await caches.open(CACHE_NAME);
    const cachedResponse = await caches.match(request);

    const fetchPromise = fetch(request).then(networkResponse => {
        if (networkResponse.ok) {
            cache.put(request, networkResponse.clone());
        }
        return networkResponse;
    }).catch(() => null);

    return cachedResponse || fetchPromise;
}

// Network First com fallback para offline page
async function networkFirstWithOffline(request) {
    try {
        const networkResponse = await fetch(request);
        if (networkResponse.ok) {
            const cache = await caches.open(CACHE_NAME);
            cache.put(request, networkResponse.clone());
        }
        return networkResponse;
    } catch (error) {
        console.log('[SW] Network failed, trying cache:', request.url);

        const cachedResponse = await caches.match(request);
        if (cachedResponse) {
            return cachedResponse;
        }

        const offlinePage = await caches.match(OFFLINE_URL);
        if (offlinePage) {
            return offlinePage;
        }

        return new Response(getOfflineHTML(), {
            headers: { 'Content-Type': 'text/html; charset=utf-8' }
        });
    }
}

// Network Only - sempre busca na rede
async function networkOnly(request) {
    try {
        return await fetch(request);
    } catch (error) {
        return new Response(JSON.stringify({ error: 'Offline' }), {
            status: 503,
            headers: { 'Content-Type': 'application/json' }
        });
    }
}

// Network First com fallback para fragmento HTMX de erro
async function networkFirstWithHTMXFallback(request) {
    try {
        const networkResponse = await fetch(request);
        return networkResponse;
    } catch (error) {
        console.log('[SW] HTMX request failed:', request.url);
        return new Response(getHTMXErrorFragment(), {
            status: 503,
            headers: {
                'Content-Type': 'text/html; charset=utf-8',
                'HX-Retarget': 'this',
                'HX-Reswap': 'innerHTML'
            }
        });
    }
}

// ==========================================================================
// HELPERS
// ==========================================================================

function isCSSorJS(url) {
    return url.pathname.endsWith('.css') || url.pathname.endsWith('.js');
}

function isStaticAsset(url) {
    const staticExtensions = ['.png', '.jpg', '.jpeg', '.gif', '.svg', '.ico', '.woff', '.woff2', '.ttf'];
    return staticExtensions.some(ext => url.pathname.endsWith(ext)) ||
           url.hostname.includes('fonts.googleapis.com') ||
           url.hostname.includes('fonts.gstatic.com');
}

function isAPIRequest(url) {
    return url.pathname.startsWith('/api/') ||
           url.pathname.includes('/count') ||
           url.pathname.includes('/resumo') ||
           url.pathname.includes('/contador');
}

function isHTMXRequest(request) {
    return request.headers.get('HX-Request') === 'true';
}

function isPageRequest(request) {
    return request.headers.get('Accept')?.includes('text/html') &&
           !request.headers.get('HX-Request');
}

function getHTMXErrorFragment() {
    return `
<div class="error-retry" style="padding: 2rem; text-align: center;">
    <div style="font-size: 3rem; color: #ef4444; margin-bottom: 1rem;">
        <i class="fas fa-wifi-slash"></i>
    </div>
    <p style="color: #64748b; margin-bottom: 1rem; font-size: 0.875rem;">
        Sem conexao. Verifique sua internet.
    </p>
    <button type="button" onclick="window.location.reload()"
            style="min-height: 44px; padding: 0.5rem 1rem; border-radius: 8px; background: #3b82f6; color: white; border: none; cursor: pointer;">
        Tentar novamente
    </button>
</div>
    `;
}

function getOfflineHTML() {
    return `
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sem Conexao - Control GCM</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: -apple-system, sans-serif;
            background: #0A1628;
            color: white;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            text-align: center;
            padding: 2rem;
        }
        h1 { font-size: 1.5rem; margin-bottom: 1rem; }
        p { color: rgba(255,255,255,0.7); margin-bottom: 2rem; }
        .btn {
            display: inline-block;
            padding: 1rem 2rem;
            background: #2563EB;
            color: white;
            text-decoration: none;
            border-radius: 8px;
            font-weight: 600;
        }
    </style>
</head>
<body>
    <div>
        <h1>Sem Conexao</h1>
        <p>Verifique sua internet e tente novamente.</p>
        <a href="/" class="btn" onclick="window.location.reload(); return false;">
            Tentar Novamente
        </a>
    </div>
    <script>
        window.addEventListener('online', () => window.location.reload());
    </script>
</body>
</html>
    `;
}

// ==========================================================================
// MENSAGENS DO CLIENTE
// ==========================================================================
self.addEventListener('message', (event) => {
    if (event.data === 'skipWaiting') {
        self.skipWaiting();
    }
    if (event.data === 'clearCache') {
        caches.keys().then(names => {
            names.forEach(name => caches.delete(name));
        });
    }
});

console.log('[SW] Service Worker v' + APP_VERSION + ' loaded');
