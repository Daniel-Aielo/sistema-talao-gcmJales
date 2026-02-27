/**
 * MVPGCM - Loading System
 * Sistema de indicadores de carregamento
 */

const Loading = {
    overlay: null,
    pageBar: null,
    activeCount: 0,
    initialized: false,

    /**
     * Inicializa o sistema de loading
     */
    init() {
        // Evitar inicializacao duplicada
        if (this.initialized) return;
        this.initialized = true;

        // Criar overlay de loading global
        if (!this.overlay) {
            this.overlay = document.createElement('div');
            this.overlay.className = 'loading-overlay';
            this.overlay.setAttribute('role', 'status');
            this.overlay.setAttribute('aria-live', 'polite');
            this.overlay.innerHTML = `
                <div class="loading-content">
                    <div class="spinner spinner-lg"></div>
                    <p class="loading-text">Carregando...</p>
                </div>
            `;
            document.body.appendChild(this.overlay);
        }

        // Criar barra de progresso no topo
        if (!this.pageBar) {
            this.pageBar = document.createElement('div');
            this.pageBar.className = 'page-loading-bar';
            this.pageBar.innerHTML = '<div class="progress-bar"></div>';
            document.body.appendChild(this.pageBar);
        }
    },

    /**
     * Mostra o overlay de loading
     * @param {string} message - Mensagem opcional
     */
    show(message = 'Carregando...') {
        this.activeCount++;
        const textEl = this.overlay.querySelector('.loading-text');
        if (textEl) {
            textEl.textContent = message;
        }
        this.overlay.classList.add('show');
    },

    /**
     * Esconde o overlay de loading
     */
    hide() {
        // Proteger contra valores negativos
        this.activeCount = Math.max(0, this.activeCount - 1);
        if (this.activeCount === 0) {
            this.overlay.classList.remove('show');
        }
    },

    /**
     * Forca o fechamento do loading
     */
    forceHide() {
        this.activeCount = 0;
        this.overlay.classList.remove('show');
    },

    /**
     * Mostra a barra de progresso no topo
     */
    showBar() {
        this.pageBar.classList.add('active');
    },

    /**
     * Esconde a barra de progresso
     */
    hideBar() {
        this.pageBar.classList.remove('active');
    },

    /**
     * Adiciona loading state a um botao
     * @param {HTMLElement} btn - Elemento do botao
     */
    buttonStart(btn) {
        if (!btn) return;
        btn.classList.add('btn-loading');
        btn.disabled = true;
    },

    /**
     * Remove loading state de um botao
     * @param {HTMLElement} btn - Elemento do botao
     */
    buttonStop(btn) {
        if (!btn) return;
        btn.classList.remove('btn-loading');
        btn.disabled = false;
    },

    /**
     * Cria um skeleton placeholder
     * @param {string} type - Tipo: text, avatar, card, table-row
     * @param {Object} options - Opcoes adicionais
     * @returns {HTMLElement} - Elemento skeleton
     */
    createSkeleton(type = 'text', options = {}) {
        const el = document.createElement('div');
        el.className = 'skeleton';

        switch (type) {
            case 'text':
                el.classList.add('skeleton-text');
                if (options.width) el.classList.add(options.width);
                break;
            case 'avatar':
                el.classList.add('skeleton-avatar');
                if (options.size) el.classList.add(options.size);
                break;
            case 'card':
                el.classList.add('skeleton-card');
                break;
            case 'table-row':
                el.classList.add('skeleton-table-row');
                const cells = options.cells || 5;
                for (let i = 0; i < cells; i++) {
                    const cell = document.createElement('div');
                    cell.className = 'skeleton skeleton-table-cell';
                    el.appendChild(cell);
                }
                break;
        }

        return el;
    },

    /**
     * Configura auto-loading para formularios
     * Adiciona loading state ao botao submit quando form e enviado
     */
    setupFormAutoLoading() {
        document.querySelectorAll('form:not([data-no-loading])').forEach(form => {
            // Evitar listeners duplicados
            if (form.dataset.loadingInitialized) return;
            form.dataset.loadingInitialized = 'true';

            form.addEventListener('submit', (e) => {
                // Encontrar botao de submit
                const submitBtn = form.querySelector('button[type="submit"], input[type="submit"], .btn-submit');
                if (submitBtn && !submitBtn.classList.contains('btn-loading')) {
                    this.buttonStart(submitBtn);

                    // Salvar texto original para restaurar em caso de erro
                    submitBtn.dataset.originalText = submitBtn.innerHTML;
                }
            });
        });
    },

    htmxIntegrationInitialized: false,

    /**
     * Configura integracao com HTMX
     * Adiciona loading states automaticos para requisicoes HTMX
     */
    setupHtmxIntegration() {
        // Evitar listeners duplicados
        if (this.htmxIntegrationInitialized) return;
        this.htmxIntegrationInitialized = true;

        // HTMX request started
        document.body.addEventListener('htmx:beforeRequest', (e) => {
            const trigger = e.detail.elt;

            // Se o trigger for um botao, adicionar loading
            if (trigger.matches('button, .btn, [type="submit"]')) {
                this.buttonStart(trigger);
                trigger.dataset.htmxLoading = 'true';
            }

            // Se tiver indicador definido, mostrar
            const indicator = trigger.getAttribute('hx-indicator');
            if (indicator) {
                const indicatorEl = document.querySelector(indicator);
                if (indicatorEl) {
                    indicatorEl.classList.add('show');
                }
            }
        });

        // HTMX request completed
        document.body.addEventListener('htmx:afterRequest', (e) => {
            const trigger = e.detail.elt;

            // Remover loading do botao
            if (trigger.dataset.htmxLoading === 'true') {
                this.buttonStop(trigger);
                delete trigger.dataset.htmxLoading;
            }
        });

        // HTMX request error
        document.body.addEventListener('htmx:responseError', (e) => {
            const trigger = e.detail.elt;

            // Remover loading em caso de erro
            if (trigger.dataset.htmxLoading === 'true') {
                this.buttonStop(trigger);
                delete trigger.dataset.htmxLoading;
            }
        });
    },

    /**
     * Restaura botao apos erro de submit
     * @param {HTMLElement} btn - Elemento do botao
     */
    buttonRestore(btn) {
        if (!btn) return;
        this.buttonStop(btn);
        if (btn.dataset.originalText) {
            btn.innerHTML = btn.dataset.originalText;
            delete btn.dataset.originalText;
        }
    }
};

// Auto-inicializar
document.addEventListener('DOMContentLoaded', () => {
    Loading.init();
    Loading.setupFormAutoLoading();
    Loading.setupHtmxIntegration();
});

// Exportar para uso global
window.Loading = Loading;
