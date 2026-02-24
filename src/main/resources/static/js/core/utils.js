/**
 * MVPGCM - Utility Functions
 * Funcoes utilitarias gerais
 */

const Utils = {
    /**
     * Formata data para exibicao
     * @param {Date|string} date - Data a formatar
     * @param {string} format - Formato: 'date', 'datetime', 'time', 'relative'
     * @returns {string} - Data formatada
     */
    formatDate(date, format = 'date') {
        const d = date instanceof Date ? date : new Date(date);

        if (isNaN(d.getTime())) return '-';

        const pad = (n) => n.toString().padStart(2, '0');

        const day = pad(d.getDate());
        const month = pad(d.getMonth() + 1);
        const year = d.getFullYear();
        const hours = pad(d.getHours());
        const minutes = pad(d.getMinutes());

        switch (format) {
            case 'date':
                return `${day}/${month}/${year}`;
            case 'datetime':
                return `${day}/${month}/${year} ${hours}:${minutes}`;
            case 'time':
                return `${hours}:${minutes}`;
            case 'relative':
                return this.getRelativeTime(d);
            case 'iso':
                return d.toISOString().split('T')[0];
            default:
                return `${day}/${month}/${year}`;
        }
    },

    /**
     * Retorna tempo relativo (ex: "ha 5 minutos")
     * @param {Date} date - Data
     * @returns {string} - Tempo relativo
     */
    getRelativeTime(date) {
        const now = new Date();
        const diff = now - date;
        const seconds = Math.floor(diff / 1000);
        const minutes = Math.floor(seconds / 60);
        const hours = Math.floor(minutes / 60);
        const days = Math.floor(hours / 24);

        if (seconds < 60) return 'agora';
        if (minutes < 60) return `ha ${minutes} min`;
        if (hours < 24) return `ha ${hours}h`;
        if (days < 7) return `ha ${days} dia${days > 1 ? 's' : ''}`;

        return this.formatDate(date, 'date');
    },

    /**
     * Formata numero como moeda BRL
     * @param {number} value - Valor
     * @returns {string} - Valor formatado
     */
    formatCurrency(value) {
        return new Intl.NumberFormat('pt-BR', {
            style: 'currency',
            currency: 'BRL'
        }).format(value);
    },

    /**
     * Formata numero com separadores de milhar
     * @param {number} value - Valor
     * @param {number} decimals - Casas decimais
     * @returns {string} - Numero formatado
     */
    formatNumber(value, decimals = 0) {
        return new Intl.NumberFormat('pt-BR', {
            minimumFractionDigits: decimals,
            maximumFractionDigits: decimals
        }).format(value);
    },

    /**
     * Debounce de funcao
     * @param {Function} func - Funcao a ser executada
     * @param {number} wait - Tempo de espera em ms
     * @returns {Function} - Funcao com debounce
     */
    debounce(func, wait = 300) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },

    /**
     * Throttle de funcao
     * @param {Function} func - Funcao a ser executada
     * @param {number} limit - Intervalo minimo em ms
     * @returns {Function} - Funcao com throttle
     */
    throttle(func, limit = 300) {
        let inThrottle;
        return function(...args) {
            if (!inThrottle) {
                func.apply(this, args);
                inThrottle = true;
                setTimeout(() => inThrottle = false, limit);
            }
        };
    },

    /**
     * Copia texto para clipboard
     * @param {string} text - Texto a copiar
     * @returns {Promise<boolean>} - Sucesso
     */
    async copyToClipboard(text) {
        try {
            await navigator.clipboard.writeText(text);
            if (typeof Toast !== 'undefined') {
                Toast.success('Copiado para a area de transferencia');
            }
            return true;
        } catch (err) {
            console.error('Failed to copy:', err);
            return false;
        }
    },

    /**
     * Gera ID unico
     * @returns {string} - ID unico
     */
    generateId() {
        return 'id-' + Math.random().toString(36).substr(2, 9);
    },

    /**
     * Verifica se elemento esta visivel na viewport
     * @param {HTMLElement} el - Elemento
     * @returns {boolean} - Esta visivel
     */
    isInViewport(el) {
        const rect = el.getBoundingClientRect();
        return (
            rect.top >= 0 &&
            rect.left >= 0 &&
            rect.bottom <= (window.innerHeight || document.documentElement.clientHeight) &&
            rect.right <= (window.innerWidth || document.documentElement.clientWidth)
        );
    },

    /**
     * Scroll suave para elemento
     * @param {HTMLElement|string} target - Elemento ou seletor
     * @param {number} offset - Offset do topo
     */
    scrollTo(target, offset = 0) {
        const el = typeof target === 'string' ? document.querySelector(target) : target;
        if (!el) return;

        const top = el.getBoundingClientRect().top + window.pageYOffset - offset;
        window.scrollTo({
            top,
            behavior: 'smooth'
        });
    },

    /**
     * Escape HTML para prevenir XSS
     * @param {string} text - Texto
     * @returns {string} - Texto escapado
     */
    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    },

    /**
     * Parse de query string
     * @param {string} queryString - Query string
     * @returns {Object} - Objeto com parametros
     */
    parseQueryString(queryString = window.location.search) {
        const params = {};
        const searchParams = new URLSearchParams(queryString);
        for (const [key, value] of searchParams) {
            params[key] = value;
        }
        return params;
    },

    /**
     * Construir URL com query params
     * @param {string} base - URL base
     * @param {Object} params - Parametros
     * @returns {string} - URL completa
     */
    buildUrl(base, params = {}) {
        const url = new URL(base, window.location.origin);
        Object.entries(params).forEach(([key, value]) => {
            if (value !== null && value !== undefined && value !== '') {
                url.searchParams.set(key, value);
            }
        });
        return url.toString();
    }
};

// Exportar para uso global
window.Utils = Utils;
