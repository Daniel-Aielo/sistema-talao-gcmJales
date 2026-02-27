/**
 * MVPGCM - PWA Manager
 * Gerencia instalacao, atualizacoes e recursos PWA
 */

const PWA = {
    // Evento de install prompt capturado
    deferredPrompt: null,

    // Service Worker registration
    swRegistration: null,

    // Flag para evitar multiplas notificacoes
    updateNotified: false,

    /**
     * Inicializa o gerenciador PWA
     */
    init() {
        // Capturar evento de install prompt
        window.addEventListener('beforeinstallprompt', (e) => {
            e.preventDefault();
            this.deferredPrompt = e;
            this.showInstallButton();
            console.log('[PWA] Install prompt capturado');
        });

        // Detectar quando app foi instalado
        window.addEventListener('appinstalled', () => {
            this.deferredPrompt = null;
            this.hideInstallButton();
            console.log('[PWA] App instalado com sucesso');
            if (typeof Toast !== 'undefined') {
                Toast.success('Control GCM instalado com sucesso!');
            }
        });

        // Registrar Service Worker
        this.registerServiceWorker();

        // Verificar se ja esta instalado (standalone mode)
        if (this.isInstalled()) {
            console.log('[PWA] App rodando em modo standalone');
        }
    },

    /**
     * Registra o Service Worker e monitora atualizacoes
     */
    async registerServiceWorker() {
        if (!('serviceWorker' in navigator)) {
            console.log('[PWA] Service Worker nao suportado');
            return;
        }

        try {
            this.swRegistration = await navigator.serviceWorker.register('/sw.js');
            console.log('[PWA] Service Worker registrado');

            // Monitorar atualizacoes
            this.swRegistration.addEventListener('updatefound', () => {
                const newWorker = this.swRegistration.installing;

                newWorker.addEventListener('statechange', () => {
                    if (newWorker.state === 'installed' && navigator.serviceWorker.controller) {
                        // Nova versao disponivel
                        if (!this.updateNotified) {
                            this.updateNotified = true;
                            this.showUpdateNotification();
                        }
                    }
                });
            });

            // Verificar se ja existe uma atualizacao pendente
            if (this.swRegistration.waiting) {
                this.showUpdateNotification();
            }

        } catch (error) {
            console.error('[PWA] Erro ao registrar Service Worker:', error);
        }
    },

    /**
     * Mostra o botao de instalacao
     */
    showInstallButton() {
        const btn = document.getElementById('pwa-install-btn');
        if (btn) {
            btn.classList.remove('hidden');
            btn.addEventListener('click', () => this.promptInstall());
        }

        // Tambem mostrar na sidebar se existir
        const sidebarBtn = document.querySelector('.sidebar-install-btn');
        if (sidebarBtn) {
            sidebarBtn.classList.remove('hidden');
            sidebarBtn.addEventListener('click', () => this.promptInstall());
        }
    },

    /**
     * Esconde o botao de instalacao
     */
    hideInstallButton() {
        const btn = document.getElementById('pwa-install-btn');
        if (btn) btn.classList.add('hidden');

        const sidebarBtn = document.querySelector('.sidebar-install-btn');
        if (sidebarBtn) sidebarBtn.classList.add('hidden');
    },

    /**
     * Exibe o prompt de instalacao
     */
    async promptInstall() {
        if (!this.deferredPrompt) {
            console.log('[PWA] Prompt de instalacao nao disponivel');
            return;
        }

        // Mostrar prompt nativo
        this.deferredPrompt.prompt();

        // Aguardar escolha do usuario
        const { outcome } = await this.deferredPrompt.userChoice;
        console.log('[PWA] Resultado do prompt:', outcome);

        // Limpar referencia (so pode ser usado uma vez)
        this.deferredPrompt = null;
    },

    /**
     * Mostra notificacao de atualizacao disponivel
     */
    showUpdateNotification() {
        console.log('[PWA] Nova versao disponivel');

        // Criar banner se nao existir
        let banner = document.getElementById('pwa-update-banner');
        if (!banner) {
            banner = document.createElement('div');
            banner.id = 'pwa-update-banner';
            banner.className = 'pwa-update-banner';
            banner.innerHTML = `
                <div class="pwa-update-content">
                    <i class="fas fa-sync-alt"></i>
                    <span>Nova versao disponivel</span>
                </div>
                <div class="pwa-update-actions">
                    <button type="button" class="btn btn-sm btn-primary" onclick="PWA.applyUpdate()">
                        Atualizar
                    </button>
                    <button type="button" class="btn btn-sm btn-ghost" onclick="PWA.dismissUpdate()">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
            `;
            document.body.appendChild(banner);
        }

        // Animar entrada
        requestAnimationFrame(() => {
            banner.classList.add('visible');
        });
    },

    /**
     * Aplica a atualizacao (reload)
     */
    applyUpdate() {
        if (this.swRegistration && this.swRegistration.waiting) {
            // Enviar mensagem para SW ativar nova versao
            this.swRegistration.waiting.postMessage('skipWaiting');
        }

        // Recarregar pagina
        window.location.reload();
    },

    /**
     * Dispensa notificacao de atualizacao
     */
    dismissUpdate() {
        const banner = document.getElementById('pwa-update-banner');
        if (banner) {
            banner.classList.remove('visible');
            setTimeout(() => banner.remove(), 300);
        }
    },

    /**
     * Verifica se o app esta instalado (modo standalone)
     * @returns {boolean}
     */
    isInstalled() {
        return window.matchMedia('(display-mode: standalone)').matches ||
               window.navigator.standalone === true;
    },

    /**
     * Verifica se o navegador suporta PWA
     * @returns {boolean}
     */
    isSupported() {
        return 'serviceWorker' in navigator && 'PushManager' in window;
    },

    /**
     * Verifica se esta online
     * @returns {boolean}
     */
    isOnline() {
        return navigator.onLine;
    },

    /**
     * Registra callback para mudancas de conexao
     * @param {Function} callback - Funcao chamada com status (online/offline)
     */
    onConnectionChange(callback) {
        window.addEventListener('online', () => callback(true));
        window.addEventListener('offline', () => callback(false));
    }
};

// Auto-inicializar quando DOM estiver pronto
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', () => PWA.init());
} else {
    PWA.init();
}

// Exportar para uso global
window.PWA = PWA;
