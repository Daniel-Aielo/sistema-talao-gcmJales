/**
 * Talao Lista JS — Control GCM
 * Comportamentos PREMIUM da tela de listagem de taloes
 */

const TalaoLista = (function() {
    'use strict';

    // Seletores Atualizados para o Estilo Premium
    const selectors = {
        tempoBadges: '.tempo-badge',
        filtersToggle: '.filters-toggle',
        filtersContent: '.filters-content',
        dataInicio: '#dataInicio',
        dataFim: '#dataFim',
        periodoRapido: '#periodoRapido',
        tableRows: '.table-row',
        actionBtns: '.action-btn',
        searchInput: '#busca-input'
    };

    /**
     * Inicializa os componentes da tela
     */
    function init() {
        initFilters();
        initTempos();
        initTableInteractivity();
        initKeyboardNavigation();
        initToasts();

        // Atualiza tempos a cada minuto
        setInterval(atualizarTempos, 60000);

        // Re-inicializa interatividade apos swaps do HTMX
        document.body.addEventListener('htmx:afterSwap', function(event) {
            if (event.detail.target.id === 'talao-table-container' ||
                event.detail.target.id === 'talao-rows-fragment') {
                initTableInteractivity();
                initTempos();
            }
        });
    }

    /**
     * Gerenciamento de Filtros (Gaveta Premium)
     */
    function initFilters() {
        const toggle = document.querySelector(selectors.filtersToggle);
        const content = document.querySelector(selectors.filtersContent);

        if (toggle && content) {
            toggle.addEventListener('click', function() {
                const isVisible = content.classList.toggle('show');
                this.setAttribute('aria-expanded', isVisible);

                // Salva estado da gaveta na sessao (opcional)
                localStorage.setItem('gcm_filters_expanded', isVisible);
            });

            // Recupera estado anterior
            if (localStorage.getItem('gcm_filters_expanded') === 'true') {
                content.classList.add('show');
                toggle.setAttribute('aria-expanded', 'true');
            }
        }

        detectarPeriodo();
    }

    /**
     * Atualiza badges de tempo dos taloes em aberto (Dashboard Command Center)
     */
    function initTempos() {
        atualizarTempos();
    }

    function atualizarTempos() {
        document.querySelectorAll(selectors.tempoBadges).forEach(function(el) {
            const aberturaStr = el.dataset.abertura;
            if (!aberturaStr) return;

            // Suporta formatos ISO e legados
            const parts = aberturaStr.split(/[-T:]/);
            const abertura = new Date(parts[0], parts[1]-1, parts[2], parts[3], parts[4], parts[5] || 0);
            const agora = new Date();
            const diff = Math.max(0, Math.floor((agora - abertura) / 1000 / 60));

            if (diff < 1) {
                el.textContent = 'agora';
            } else if (diff < 60) {
                el.textContent = diff + 'min';
            } else {
                const horas = Math.floor(diff / 60);
                const mins = diff % 60;
                el.textContent = horas + 'h' + (mins > 0 ? mins.toString().padStart(2, '0') : '');
            }

            // Aplicar classes de alerta visual baseadas no tempo
            el.classList.remove('alerta', 'critico');
            const card = el.closest('.card-talao-aberto');
            if (card) {
                card.classList.remove('alerta', 'critico');
            }

            if (diff > 120) {
                el.classList.add('critico');
                if (card) card.classList.add('critico');
            } else if (diff > 60) {
                el.classList.add('alerta');
                if (card) card.classList.add('alerta');
            }
        });
    }

    /**
     * Interatividade da Tabela (Enterprise Style)
     */
    function initTableInteractivity() {
        document.querySelectorAll(selectors.tableRows).forEach(row => {
            // Evita duplicar listeners se o HTMX re-inserir elementos sem fragmento
            if (row.dataset.initialized) return;
            row.dataset.initialized = "true";

            row.addEventListener('click', function(e) {
                // Se clicou num botao de acao ou link, nao navega para a linha inteira
                if (e.target.closest('.cell-actions') || e.target.closest('a') || e.target.closest('button')) {
                    return;
                }

                if (e.ctrlKey || e.metaKey) {
                    e.preventDefault();
                    this.classList.toggle('row-selected');
                } else {
                    handleRowClick(e, this);
                }
            });

            // Efeito visual sutil ao interagir com acoes
            row.querySelectorAll(selectors.actionBtns).forEach(btn => {
                btn.addEventListener('mouseenter', () => row.classList.add('row-action-hover'));
                btn.addEventListener('mouseleave', () => row.classList.remove('row-action-hover'));
            });
        });
    }

    function handleRowClick(event, row) {
        const href = row.dataset.href;
        if (!href) return;

        // Feedback visual de clique
        row.style.background = 'rgba(59, 130, 246, 0.2)';
        
        setTimeout(() => {
            window.location.href = href;
        }, 100);
    }

    /**
     * Toast Notifications (Auto-dismiss + Click to close)
     */
    function initToasts() {
        document.querySelectorAll('.alert').forEach(function(alert) {
            // Fecha ao clicar
            alert.addEventListener('click', function() {
                this.style.animation = 'toast-out 0.3s ease forwards';
                setTimeout(() => this.remove(), 300);
            });

            // Auto-remove apos animacao
            setTimeout(() => {
                if (alert.parentNode) {
                    alert.remove();
                }
            }, 5000);
        });
    }

    /**
     * Navegacao por teclado (Acessibilidade Tática)
     */
    function initKeyboardNavigation() {
        document.addEventListener('keydown', function(e) {
            const focused = document.activeElement;
            if (!focused || !focused.classList.contains('table-row')) return;

            if (e.key === 'Enter' || e.key === ' ') {
                if (e.target.tagName !== 'BUTTON' && e.target.tagName !== 'A') {
                    e.preventDefault();
                    focused.click();
                }
            } else if (e.key === 'ArrowDown') {
                e.preventDefault();
                const next = focused.nextElementSibling;
                if (next && next.classList.contains('table-row')) next.focus();
            } else if (e.key === 'ArrowUp') {
                e.preventDefault();
                const prev = focused.previousElementSibling;
                if (prev && prev.classList.contains('table-row')) prev.focus();
            }
        });
    }

    /**
     * Utilitarios de Filtro e Periodo
     */
    function aplicarPeriodo(periodo) {
        const dataInicioEl = document.querySelector(selectors.dataInicio);
        const dataFimEl = document.querySelector(selectors.dataFim);
        if (!dataInicioEl || !dataFimEl) return;

        const hoje = new Date();
        let inicio, fim;

        switch(periodo) {
            case 'hoje':
                inicio = fim = formatarData(hoje);
                break;
            case '7dias':
                fim = formatarData(hoje);
                inicio = formatarData(new Date(hoje.getTime() - 7 * 24 * 60 * 60 * 1000));
                break;
            case '15dias':
                fim = formatarData(hoje);
                inicio = formatarData(new Date(hoje.getTime() - 15 * 24 * 60 * 60 * 1000));
                break;
            case 'mes':
                inicio = formatarData(new Date(hoje.getFullYear(), hoje.getMonth(), 1));
                fim = formatarData(hoje);
                break;
            case 'ano':
                inicio = formatarData(new Date(hoje.getFullYear(), 0, 1));
                fim = formatarData(hoje);
                break;
            default:
                return;
        }

        dataInicioEl.value = inicio;
        dataFimEl.value = fim;

        // Dispara eventos para o HTMX detectar a mudança e atualizar a tabela
        dataInicioEl.dispatchEvent(new Event('change', { bubbles: true }));
        dataFimEl.dispatchEvent(new Event('change', { bubbles: true }));
    }

    function formatarData(data) {
        return data.toISOString().split('T')[0];
    }

    function limparPeriodoRapido() {
        const select = document.querySelector(selectors.periodoRapido);
        if (select) select.value = '';
    }

    function detectarPeriodo() {
        const dataInicioEl = document.querySelector(selectors.dataInicio);
        const dataFimEl = document.querySelector(selectors.dataFim);
        const select = document.querySelector(selectors.periodoRapido);

        if (!dataInicioEl || !dataFimEl || !select) return;

        const dataInicio = dataInicioEl.value;
        const dataFim = dataFimEl.value;
        const hoje = formatarData(new Date());

        if (!dataInicio || !dataFim) return;

        if (dataInicio === dataFim && dataInicio === hoje) {
            select.value = 'hoje';
        } else if (dataInicio === formatarData(new Date(new Date().getFullYear(), new Date().getMonth(), 1)) &&
                   dataFim === hoje) {
            select.value = 'mes';
        }
    }

    // API Publica
    return {
        init,
        aplicarPeriodo,
        limparPeriodoRapido
    };

})();

// Inicializa quando o DOM estiver pronto
document.addEventListener('DOMContentLoaded', TalaoLista.init);

// Expõe funcoes globais para o HTMX e eventos inline
window.aplicarPeriodo = TalaoLista.aplicarPeriodo;
window.limparPeriodoRapido = TalaoLista.limparPeriodoRapido;
