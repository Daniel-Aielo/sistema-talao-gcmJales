/**
 * MVPGCM - HTMX Configuration
 * Configuracoes e eventos do HTMX
 */

const HTMXConfig = {
    csrfToken: null,
    csrfHeader: 'X-CSRF-TOKEN',

    /**
     * Inicializa configuracoes do HTMX
     */
    init() {
        // Obter token CSRF da meta tag
        const csrfMeta = document.querySelector('meta[name="_csrf"]');
        const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');

        if (csrfMeta) {
            this.csrfToken = csrfMeta.content;
        }
        if (csrfHeaderMeta) {
            this.csrfHeader = csrfHeaderMeta.content;
        }

        // Configurar eventos HTMX
        this.setupEvents();
    },

    /**
     * Configura listeners de eventos HTMX
     */
    setupEvents() {
        // Adicionar CSRF token em todas as requisicoes
        document.body.addEventListener('htmx:configRequest', (evt) => {
            if (this.csrfToken) {
                evt.detail.headers[this.csrfHeader] = this.csrfToken;
            }
        });

        // Mostrar loading bar durante requisicoes
        document.body.addEventListener('htmx:beforeRequest', (evt) => {
            if (typeof Loading !== 'undefined') {
                Loading.showBar();
            }
        });

        // Esconder loading bar apos requisicao
        document.body.addEventListener('htmx:afterRequest', (evt) => {
            if (typeof Loading !== 'undefined') {
                Loading.hideBar();
            }
        });

        // Re-inicializar componentes apos swap
        document.body.addEventListener('htmx:afterSwap', (evt) => {
            // Destruir tooltips no target antes de reinicializar
            if (typeof bootstrap !== 'undefined' && bootstrap.Tooltip) {
                evt.detail.target.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => {
                    const existing = bootstrap.Tooltip.getInstance(el);
                    if (existing) existing.dispose();
                });
            }
            this.reinitializeComponents(evt.detail.target);
        });

        // Re-inicializar apos settle (transicoes CSS completas)
        document.body.addEventListener('htmx:afterSettle', (evt) => {
            // Reinicializar tooltips Bootstrap se disponivel
            if (typeof bootstrap !== 'undefined' && bootstrap.Tooltip) {
                const tooltips = evt.detail.target.querySelectorAll('[data-bs-toggle="tooltip"]');
                tooltips.forEach(el => {
                    // Destruir existente antes de criar nova
                    const existing = bootstrap.Tooltip.getInstance(el);
                    if (existing) existing.dispose();
                    new bootstrap.Tooltip(el);
                });
            }
        });

        // Tratar erros de requisicao
        document.body.addEventListener('htmx:responseError', (evt) => {
            console.error('HTMX Error:', evt.detail);
            if (typeof Toast !== 'undefined') {
                Toast.error('Erro ao processar requisicao. Tente novamente.');
            }
        });

        // Evento customizado para mostrar toast (via HX-Trigger header)
        document.body.addEventListener('showToast', (evt) => {
            if (typeof Toast !== 'undefined' && evt.detail) {
                const { message, type, title } = evt.detail;
                Toast.show({ message, type, title });
            }
        });

        // Evento para refresh de dados
        document.body.addEventListener('refreshData', () => {
            // Disparar refresh em elementos que tem polling
            document.querySelectorAll('[hx-trigger*="every"]').forEach(el => {
                htmx.trigger(el, 'refresh');
            });
        });
    },

    /**
     * Reinicializa componentes JS apos um swap HTMX
     * @param {HTMLElement} target - Elemento que foi atualizado
     */
    reinitializeComponents(target) {
        if (!target) return;

        // Reinicializar mascaras de input
        if (typeof InputMasks !== 'undefined') {
            InputMasks.init(target);
        }

        // Reinicializar graficos Chart.js se houver canvas
        const charts = target.querySelectorAll('canvas[data-chart]');
        if (charts.length > 0 && typeof Chart !== 'undefined') {
            charts.forEach(canvas => {
                // Destruir grafico existente se houver
                const existingChart = Chart.getChart(canvas);
                if (existingChart) {
                    existingChart.destroy();
                }
                // O grafico sera reinicializado pelo script inline do Thymeleaf
            });
        }

        // Disparar evento customizado para outros componentes
        target.dispatchEvent(new CustomEvent('componentsReinitialized', {
            bubbles: true,
            detail: { target }
        }));
    }
};

// Auto-inicializar quando DOM estiver pronto
document.addEventListener('DOMContentLoaded', () => {
    // Aguardar HTMX estar disponivel
    if (typeof htmx !== 'undefined') {
        HTMXConfig.init();
    } else {
        // Tentar novamente apos um curto delay
        setTimeout(() => {
            if (typeof htmx !== 'undefined') {
                HTMXConfig.init();
            } else {
                console.error('HTMXConfig: HTMX nao foi carregado. Funcionalidades dinamicas podem nao funcionar corretamente.');
            }
        }, 100);
    }
});

// Exportar para uso global
window.HTMXConfig = HTMXConfig;
