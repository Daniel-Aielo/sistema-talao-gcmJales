/**
 * MVPGCM - Toast Notification System
 * Sistema de notificacoes temporarias
 */

const Toast = {
    container: null,
    defaultDuration: 4000,

    /**
     * Inicializa o sistema de toasts
     */
    init() {
        // Criar container se nao existir
        if (!this.container) {
            this.container = document.createElement('div');
            this.container.className = 'toast-container';
            this.container.setAttribute('role', 'region');
            this.container.setAttribute('aria-label', 'Notificacoes');
            document.body.appendChild(this.container);
        }
    },

    /**
     * Exibe um toast
     * @param {Object} options - Opcoes do toast
     * @param {string} options.message - Mensagem principal
     * @param {string} options.title - Titulo (opcional)
     * @param {string} options.type - Tipo: success, error, warning, info
     * @param {number} options.duration - Duracao em ms (0 = nao fecha automaticamente)
     */
    show(options) {
        const {
            message,
            title = '',
            type = 'info',
            duration = this.defaultDuration
        } = options;

        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.setAttribute('role', 'alert');
        toast.setAttribute('aria-live', 'polite');

        const icons = {
            success: 'fas fa-check-circle',
            error: 'fas fa-times-circle',
            warning: 'fas fa-exclamation-triangle',
            info: 'fas fa-info-circle'
        };

        toast.innerHTML = `
            <i class="toast-icon ${icons[type] || icons.info}"></i>
            <div class="toast-content">
                ${title ? `<div class="toast-title">${this.escapeHtml(title)}</div>` : ''}
                <div class="toast-message">${this.escapeHtml(message)}</div>
            </div>
            <button type="button" class="toast-close" aria-label="Fechar notificacao">
                <i class="fas fa-times"></i>
            </button>
            ${duration > 0 ? '<div class="toast-progress"></div>' : ''}
        `;

        // Botao de fechar
        const closeBtn = toast.querySelector('.toast-close');
        closeBtn.addEventListener('click', () => this.hide(toast));

        // Adicionar ao container
        this.container.appendChild(toast);

        // Auto-fechar apos duration
        if (duration > 0) {
            const progress = toast.querySelector('.toast-progress');
            if (progress) {
                progress.style.animationDuration = `${duration}ms`;
            }
            setTimeout(() => this.hide(toast), duration);
        }

        return toast;
    },

    /**
     * Esconde e remove um toast
     * @param {HTMLElement} toast - Elemento do toast
     */
    hide(toast) {
        if (!toast || !toast.parentNode) return;

        toast.classList.add('toast-hiding');
        setTimeout(() => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 300);
    },

    /**
     * Atalho para toast de sucesso
     * @param {string} message - Mensagem
     * @param {string} title - Titulo opcional
     */
    success(message, title = '') {
        return this.show({ message, title, type: 'success' });
    },

    /**
     * Atalho para toast de erro
     * @param {string} message - Mensagem
     * @param {string} title - Titulo opcional
     */
    error(message, title = 'Erro') {
        return this.show({ message, title, type: 'error', duration: 6000 });
    },

    /**
     * Atalho para toast de aviso
     * @param {string} message - Mensagem
     * @param {string} title - Titulo opcional
     */
    warning(message, title = 'Atenção') {
        return this.show({ message, title, type: 'warning', duration: 5000 });
    },

    /**
     * Atalho para toast informativo
     * @param {string} message - Mensagem
     * @param {string} title - Titulo opcional
     */
    info(message, title = '') {
        return this.show({ message, title, type: 'info' });
    },

    /**
     * Escapa HTML para prevenir XSS - delega para Utils.escapeHtml
     * @param {string} text - Texto a ser escapado
     * @returns {string} - Texto escapado
     */
    escapeHtml(text) {
        if (typeof Utils !== 'undefined' && Utils.escapeHtml) {
            return Utils.escapeHtml(text);
        }
        // Fallback caso Utils nao esteja disponivel
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
};

// Auto-inicializar quando DOM estiver pronto
document.addEventListener('DOMContentLoaded', () => Toast.init());

// Exportar para uso global
window.Toast = Toast;
