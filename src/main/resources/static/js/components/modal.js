/**
 * MVPGCM - Dynamic Modal Component
 * Sistema de modal dinâmico integrado com HTMX
 */

const DynamicModal = {
    container: null,
    content: null,
    isOpen: false,
    initialized: false,

    /**
     * Inicializa o componente
     */
    init() {
        // Evitar inicializacao duplicada
        if (this.initialized) return;
        this.initialized = true;

        this.container = document.getElementById('modal-container');
        this.content = document.getElementById('modal-content');

        if (!this.container || !this.content) {
            console.warn('DynamicModal: Container ou content não encontrado');
            return;
        }

        // Listener para tecla ESC (apenas uma vez)
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && this.isOpen) {
                this.hide();
            }
        });

        // Listener para evento HTMX de fechamento
        document.body.addEventListener('closeModal', () => {
            this.hide();
        });
    },

    /**
     * Exibe o modal
     */
    show() {
        if (!this.container) return;

        this.container.style.display = 'flex';
        this.isOpen = true;

        // Prevenir scroll do body
        document.body.style.overflow = 'hidden';

        // Animar entrada
        requestAnimationFrame(() => {
            this.container.classList.add('modal-open');
        });

        // Focar no primeiro input se houver
        setTimeout(() => {
            const firstInput = this.content.querySelector('input:not([type="hidden"]), textarea, select');
            if (firstInput) {
                firstInput.focus();
            }
        }, 100);
    },

    /**
     * Esconde o modal
     */
    hide() {
        if (!this.container) return;

        this.container.classList.remove('modal-open');
        this.isOpen = false;

        // Restaurar scroll do body
        document.body.style.overflow = '';

        // Aguardar animação e esconder
        setTimeout(() => {
            this.container.style.display = 'none';
            // Limpar conteúdo
            if (this.content) {
                this.content.innerHTML = '';
            }
        }, 200);
    },

    /**
     * Abre modal com conteúdo carregado via HTMX
     * @param {string} url - URL para carregar conteúdo
     * @param {Object} options - Opções adicionais (target, swap, etc)
     */
    open(url, options = {}) {
        if (!this.content) return;

        // Mostrar loading
        this.content.innerHTML = `
            <div class="modal-loading">
                <div class="loading-spinner"></div>
                <span>Carregando...</span>
            </div>
        `;
        this.show();

        // Disparar requisição HTMX
        if (typeof htmx !== 'undefined') {
            htmx.ajax('GET', url, {
                target: '#modal-content',
                swap: 'innerHTML'
            });
        } else {
            console.error('DynamicModal: HTMX não está disponível');
            this.content.innerHTML = '<div class="modal-error">Erro ao carregar conteúdo</div>';
        }
    },

    /**
     * Confirma uma ação com modal de confirmação
     * @param {string} message - Mensagem de confirmação
     * @param {Function} onConfirm - Callback para confirmação
     * @param {Object} options - Opções (title, confirmText, cancelText, type)
     */
    confirm(message, onConfirm, options = {}) {
        const {
            title = 'Confirmar',
            confirmText = 'Confirmar',
            cancelText = 'Cancelar',
            type = 'warning' // warning, danger, info
        } = options;

        const iconMap = {
            warning: 'fas fa-exclamation-triangle',
            danger: 'fas fa-trash-alt',
            info: 'fas fa-info-circle'
        };

        this.content.innerHTML = `
            <div class="modal-confirm modal-confirm-${type}">
                <div class="modal-confirm-icon">
                    <i class="${iconMap[type] || iconMap.warning}"></i>
                </div>
                <h3 class="modal-confirm-title">${title}</h3>
                <p class="modal-confirm-message">${message}</p>
                <div class="modal-confirm-actions">
                    <button type="button" class="btn" onclick="DynamicModal.hide()">${cancelText}</button>
                    <button type="button" class="btn btn-${type === 'danger' ? 'danger' : 'primary'}" id="modal-confirm-btn">${confirmText}</button>
                </div>
            </div>
        `;

        this.show();

        // Bind do botão de confirmação
        document.getElementById('modal-confirm-btn').onclick = () => {
            this.hide();
            if (typeof onConfirm === 'function') {
                onConfirm();
            }
        };
    }
};

// Auto-inicializar quando DOM estiver pronto
document.addEventListener('DOMContentLoaded', () => {
    DynamicModal.init();
});

// Exportar para uso global
window.DynamicModal = DynamicModal;
