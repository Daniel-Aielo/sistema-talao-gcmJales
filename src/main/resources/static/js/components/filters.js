/**
 * MVPGCM - Filtros Colapsiveis
 * Componente para toggle de filtros no mobile
 */

const Filters = {
    /**
     * Inicializa todos os filtros colapsiveis na pagina
     */
    init() {
        const wrappers = document.querySelectorAll('.filters-wrapper');
        wrappers.forEach(wrapper => this.initWrapper(wrapper));
    },

    /**
     * Inicializa um wrapper de filtros
     */
    initWrapper(wrapper) {
        // Evitar inicializacao duplicada
        if (wrapper.dataset.filtersInitialized) return;
        wrapper.dataset.filtersInitialized = 'true';

        const toggle = wrapper.querySelector('.filters-toggle');
        const content = wrapper.querySelector('.filters-content');

        if (!toggle || !content) return;

        // Contar filtros ativos
        this.updateFilterCount(wrapper);

        // Evento de toggle
        toggle.addEventListener('click', (e) => {
            e.preventDefault();
            wrapper.classList.toggle('open');

            // Acessibilidade
            const isExpanded = wrapper.classList.contains('open');
            toggle.setAttribute('aria-expanded', isExpanded);
            content.setAttribute('aria-hidden', !isExpanded);
        });

        // Fechar ao submeter o form
        const form = content.querySelector('form') || content.closest('form');
        if (form && !form.dataset.filtersFormInitialized) {
            form.dataset.filtersFormInitialized = 'true';
            form.addEventListener('submit', () => {
                // Manter aberto se houver erros (opcional)
            });
        }

        // Observar mudancas nos filtros para atualizar contador
        const inputs = wrapper.querySelectorAll('select, input');
        inputs.forEach(input => {
            if (input.dataset.filtersInputInitialized) return;
            input.dataset.filtersInputInitialized = 'true';

            input.addEventListener('change', () => {
                this.updateFilterCount(wrapper);
            });
        });
    },

    /**
     * Atualiza contador de filtros ativos
     */
    updateFilterCount(wrapper) {
        const countBadge = wrapper.querySelector('.filters-count');
        if (!countBadge) return;

        let activeCount = 0;

        // Contar selects com valor
        wrapper.querySelectorAll('select').forEach(select => {
            if (select.value && select.value !== '') {
                activeCount++;
            }
        });

        // Contar inputs com valor
        wrapper.querySelectorAll('input[type="text"], input[type="date"], input[type="search"]').forEach(input => {
            if (input.value && input.value.trim() !== '') {
                activeCount++;
            }
        });

        // Atualizar badge
        if (activeCount > 0) {
            countBadge.textContent = activeCount;
            countBadge.style.display = '';
        } else {
            countBadge.style.display = 'none';
        }

        // Se tem filtros ativos, abrir automaticamente no mobile na primeira vez
        if (activeCount > 0 && !wrapper.dataset.initialized) {
            wrapper.classList.add('open');
        }
        wrapper.dataset.initialized = 'true';
    },

    /**
     * Abre um wrapper de filtros
     */
    open(wrapper) {
        if (typeof wrapper === 'string') {
            wrapper = document.querySelector(wrapper);
        }
        if (wrapper) {
            wrapper.classList.add('open');
        }
    },

    /**
     * Fecha um wrapper de filtros
     */
    close(wrapper) {
        if (typeof wrapper === 'string') {
            wrapper = document.querySelector(wrapper);
        }
        if (wrapper) {
            wrapper.classList.remove('open');
        }
    },

    /**
     * Toggle de um wrapper de filtros
     */
    toggle(wrapper) {
        if (typeof wrapper === 'string') {
            wrapper = document.querySelector(wrapper);
        }
        if (wrapper) {
            wrapper.classList.toggle('open');
        }
    }
};

// Auto-inicializar
document.addEventListener('DOMContentLoaded', () => Filters.init());

// Exportar para uso global
window.Filters = Filters;
