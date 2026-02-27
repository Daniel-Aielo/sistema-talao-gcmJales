/**
 * MVPGCM - Control GCM Jales
 * Arquivo principal de inicializacao JavaScript
 *
 * Este arquivo eh o entry point que coordena a inicializacao
 * de todos os modulos JS do sistema.
 */

(function() {
    'use strict';

    /**
     * Aplicacao principal
     */
    const App = {
        /**
         * Inicializa a aplicacao
         */
        init() {
            console.log('MVPGCM: Inicializando aplicacao...');

            // Inicializar sistemas core
            this.initCoreSystems();

            // Inicializar componentes globais
            this.initGlobalComponents();

            // Processar flash messages
            this.processFlashMessages();

            // Setup de formularios
            this.setupForms();

            console.log('MVPGCM: Aplicacao inicializada');
        },

        /**
         * Inicializa sistemas core
         */
        initCoreSystems() {
            // Toast (ja auto-inicializa, mas garantir)
            if (typeof Toast !== 'undefined' && Toast.init) {
                Toast.init();
            }

            // Loading overlay
            if (typeof Loading !== 'undefined' && Loading.init) {
                Loading.init();
            }

            // HTMX config
            if (typeof HTMXConfig !== 'undefined' && HTMXConfig.init) {
                HTMXConfig.init();
            }

            // Input masks
            if (typeof InputMasks !== 'undefined' && InputMasks.init) {
                InputMasks.init();
            }
        },

        /**
         * Inicializa componentes globais
         */
        initGlobalComponents() {
            // Sidebar ja auto-inicializa via DOMContentLoaded em sidebar.js

            // Inicializar tooltips Bootstrap se disponivel
            if (typeof bootstrap !== 'undefined' && bootstrap.Tooltip) {
                document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => {
                    // Destruir tooltip existente antes de criar nova (evita vazamento de memoria)
                    const existing = bootstrap.Tooltip.getInstance(el);
                    if (existing) existing.dispose();
                    new bootstrap.Tooltip(el);
                });
            }

            // Inicializar popovers Bootstrap
            if (typeof bootstrap !== 'undefined' && bootstrap.Popover) {
                document.querySelectorAll('[data-bs-toggle="popover"]').forEach(el => {
                    // Destruir popover existente antes de criar novo
                    const existing = bootstrap.Popover.getInstance(el);
                    if (existing) existing.dispose();
                    new bootstrap.Popover(el);
                });
            }

            // Confirm dialogs para links/botoes com data-confirm
            this.setupConfirmDialogs();

            // Setup de botoes de copiar
            this.setupCopyButtons();
        },

        /**
         * Processa flash messages do servidor
         */
        processFlashMessages() {
            // Mensagem de sucesso
            const flashSuccess = document.querySelector('[data-flash-success]');
            if (flashSuccess && typeof Toast !== 'undefined') {
                Toast.success(flashSuccess.dataset.flashSuccess);
            }

            // Mensagem de erro
            const flashError = document.querySelector('[data-flash-error]');
            if (flashError && typeof Toast !== 'undefined') {
                Toast.error(flashError.dataset.flashError);
            }

            // Mensagem de aviso
            const flashWarning = document.querySelector('[data-flash-warning]');
            if (flashWarning && typeof Toast !== 'undefined') {
                Toast.warning(flashWarning.dataset.flashWarning);
            }

            // Mensagem informativa
            const flashInfo = document.querySelector('[data-flash-info]');
            if (flashInfo && typeof Toast !== 'undefined') {
                Toast.info(flashInfo.dataset.flashInfo);
            }
        },

        /**
         * Setup de formularios
         */
        setupForms() {
            // Loading state em submit de forms
            document.querySelectorAll('form').forEach(form => {
                form.addEventListener('submit', function(e) {
                    // Nao aplicar em forms HTMX (eles tem proprio loading)
                    if (this.hasAttribute('hx-post') || this.hasAttribute('hx-get')) {
                        return;
                    }

                    const btn = this.querySelector('button[type="submit"]');
                    if (btn && typeof Loading !== 'undefined') {
                        Loading.buttonStart(btn);
                    }
                });
            });

            // Prevenir duplo submit
            document.querySelectorAll('form:not([data-allow-double-submit])').forEach(form => {
                form.addEventListener('submit', function(e) {
                    if (this.dataset.submitted === 'true') {
                        e.preventDefault();
                        return false;
                    }
                    this.dataset.submitted = 'true';

                    // Reset apos 10 segundos (fallback)
                    setTimeout(() => {
                        this.dataset.submitted = 'false';
                    }, 10000);
                });
            });
        },

        /**
         * Setup de dialogos de confirmacao
         */
        setupConfirmDialogs() {
            document.addEventListener('click', (e) => {
                const target = e.target.closest('[data-confirm]');
                if (!target) return;

                const message = target.dataset.confirm || 'Tem certeza que deseja realizar esta acao?';

                if (!confirm(message)) {
                    e.preventDefault();
                    e.stopPropagation();
                    return false;
                }
            });
        },

        /**
         * Setup de botoes de copiar
         */
        setupCopyButtons() {
            document.querySelectorAll('[data-copy]').forEach(btn => {
                btn.addEventListener('click', async () => {
                    const text = btn.dataset.copy;
                    if (text && typeof Utils !== 'undefined') {
                        await Utils.copyToClipboard(text);
                    }
                });
            });
        },

        /**
         * Reinicializa componentes em um container especifico
         * Util apos HTMX swaps ou conteudo dinamico
         * Delega para HTMXConfig.reinitializeComponents() para evitar duplicacao
         * @param {HTMLElement} container - Container
         */
        reinitialize(container = document) {
            // Delegar para HTMXConfig que tem a implementacao canonica
            if (typeof HTMXConfig !== 'undefined' && HTMXConfig.reinitializeComponents) {
                HTMXConfig.reinitializeComponents(container);
            }

            // Popovers (nao coberto pelo HTMXConfig)
            if (typeof bootstrap !== 'undefined' && bootstrap.Popover) {
                container.querySelectorAll('[data-bs-toggle="popover"]').forEach(el => {
                    const existing = bootstrap.Popover.getInstance(el);
                    if (existing) existing.dispose();
                    new bootstrap.Popover(el);
                });
            }
        }
    };

    // Inicializar quando DOM estiver pronto
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', () => App.init());
    } else {
        App.init();
    }

    // Exportar para uso global
    window.App = App;

})();
