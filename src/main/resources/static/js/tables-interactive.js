/**
 * CONTROL GCM - Tabelas Interativas
 * Sistema de ordenacao, filtro e acoes para tabelas
 */

(function() {
    'use strict';

    // ==========================================================================
    // CLASSE PRINCIPAL
    // ==========================================================================

    function InteractiveTable(container) {
        this.container = container;
        this.table = container.querySelector('.table-interactive__table');
        this.searchInput = container.querySelector('.table-interactive__search-input');
        this.resultsCount = container.querySelector('.table-interactive__results-count');
        this.filterBtns = container.querySelectorAll('.table-interactive__filter-btn[data-filter]');

        if (!this.table) return;

        this.tbody = this.table.querySelector('tbody');
        this.rows = Array.from(this.tbody ? this.tbody.querySelectorAll('tr') : []);
        this.originalRows = this.rows.slice();

        this.currentSort = { column: null, direction: null };
        this.currentFilter = null;

        container._interactiveTable = this;

        // Inicializar
        this._initSorting();
        this._initSearch();
        this._initFilters();
        this._initRowActions();
        this._updateResultsCount();
    }

    // ==========================================================================
    // ORDENACAO
    // ==========================================================================

    InteractiveTable.prototype._initSorting = function() {
        var self = this;
        var headers = this.table.querySelectorAll('thead th.sortable');

        headers.forEach(function(th, index) {
            th.addEventListener('click', function() {
                self._sortByColumn(index, th);
            });

            // Keyboard support
            th.setAttribute('tabindex', '0');
            th.setAttribute('role', 'button');
            th.addEventListener('keydown', function(e) {
                if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    self._sortByColumn(index, th);
                }
            });
        });
    };

    InteractiveTable.prototype._sortByColumn = function(columnIndex, th) {
        var self = this;
        var headers = this.table.querySelectorAll('thead th');

        // Determinar direcao
        var direction = 'asc';
        if (this.currentSort.column === columnIndex) {
            direction = this.currentSort.direction === 'asc' ? 'desc' : 'asc';
        }

        // Atualizar estado visual dos headers
        headers.forEach(function(header) {
            header.classList.remove('sort-asc', 'sort-desc', 'sort-active');
        });
        th.classList.add('sort-' + direction, 'sort-active');

        // Ordenar rows
        var sortedRows = this.rows.slice().sort(function(a, b) {
            var aCell = a.cells[columnIndex];
            var bCell = b.cells[columnIndex];

            if (!aCell || !bCell) return 0;

            var aValue = self._getCellSortValue(aCell);
            var bValue = self._getCellSortValue(bCell);

            // Comparacao
            var result = 0;
            if (typeof aValue === 'number' && typeof bValue === 'number') {
                result = aValue - bValue;
            } else {
                result = String(aValue).localeCompare(String(bValue), 'pt-BR', { numeric: true });
            }

            return direction === 'desc' ? -result : result;
        });

        // Re-renderizar
        this._renderRows(sortedRows);

        // Salvar estado
        this.currentSort = { column: columnIndex, direction: direction };

        // Feedback visual
        this._animateSortChange();
    };

    InteractiveTable.prototype._getCellSortValue = function(cell) {
        // Verificar data-sort-value
        if (cell.dataset.sortValue !== undefined) {
            var val = cell.dataset.sortValue;
            return isNaN(val) ? val : parseFloat(val);
        }

        // Extrair texto
        var text = cell.textContent.trim();

        // Tentar converter para numero
        var num = parseFloat(text.replace(/[^\d,.-]/g, '').replace(',', '.'));
        if (!isNaN(num)) {
            return num;
        }

        return text.toLowerCase();
    };

    InteractiveTable.prototype._animateSortChange = function() {
        var rows = this.tbody.querySelectorAll('tr');
        rows.forEach(function(row, index) {
            row.style.opacity = '0';
            row.style.transform = 'translateY(-4px)';
            setTimeout(function() {
                row.style.transition = 'opacity 0.15s, transform 0.15s';
                row.style.opacity = '1';
                row.style.transform = 'translateY(0)';
            }, index * 15);
        });
    };

    // ==========================================================================
    // BUSCA / FILTRO
    // ==========================================================================

    InteractiveTable.prototype._initSearch = function() {
        if (!this.searchInput) return;

        var self = this;
        var debounceTimer;

        this.searchInput.addEventListener('input', function() {
            clearTimeout(debounceTimer);
            debounceTimer = setTimeout(function() {
                self._filterRows();
            }, 150);
        });

        // Clear on Escape
        this.searchInput.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                this.value = '';
                self._filterRows();
            }
        });
    };

    InteractiveTable.prototype._initFilters = function() {
        if (!this.filterBtns.length) return;

        var self = this;

        this.filterBtns.forEach(function(btn) {
            btn.addEventListener('click', function() {
                var filter = this.dataset.filter;

                // Toggle filter
                if (self.currentFilter === filter) {
                    self.currentFilter = null;
                    this.classList.remove('active');
                } else {
                    self.filterBtns.forEach(function(b) { b.classList.remove('active'); });
                    self.currentFilter = filter;
                    this.classList.add('active');
                }

                self._filterRows();
            });
        });
    };

    InteractiveTable.prototype._filterRows = function() {
        var self = this;
        var searchTerm = this.searchInput ? this.searchInput.value.toLowerCase().trim() : '';
        var filter = this.currentFilter;

        var visibleRows = this.originalRows.filter(function(row) {
            // Filtro de busca
            if (searchTerm) {
                var rowText = row.textContent.toLowerCase();
                if (!rowText.includes(searchTerm)) {
                    return false;
                }
            }

            // Filtro de status/categoria
            if (filter) {
                var rowFilter = row.dataset.filter || row.dataset.status;
                if (rowFilter !== filter) {
                    return false;
                }
            }

            return true;
        });

        this.rows = visibleRows;
        this._renderRows(visibleRows);
        this._updateResultsCount();
        this._highlightSearchTerms(searchTerm);
    };

    InteractiveTable.prototype._highlightSearchTerms = function(term) {
        // Remove highlights anteriores
        this.tbody.querySelectorAll('.search-highlight').forEach(function(el) {
            var parent = el.parentNode;
            parent.replaceChild(document.createTextNode(el.textContent), el);
            parent.normalize();
        });

        if (!term) return;

        // Adicionar highlights
        var walker = document.createTreeWalker(
            this.tbody,
            NodeFilter.SHOW_TEXT,
            null,
            false
        );

        var nodesToHighlight = [];
        while (walker.nextNode()) {
            var node = walker.currentNode;
            if (node.textContent.toLowerCase().includes(term)) {
                nodesToHighlight.push(node);
            }
        }

        nodesToHighlight.forEach(function(node) {
            var text = node.textContent;
            var regex = new RegExp('(' + term.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + ')', 'gi');
            var parts = text.split(regex);

            if (parts.length > 1) {
                var fragment = document.createDocumentFragment();
                parts.forEach(function(part) {
                    if (part.toLowerCase() === term) {
                        var mark = document.createElement('mark');
                        mark.className = 'search-highlight';
                        mark.textContent = part;
                        mark.style.background = '#fef08a';
                        mark.style.padding = '0 2px';
                        mark.style.borderRadius = '2px';
                        fragment.appendChild(mark);
                    } else {
                        fragment.appendChild(document.createTextNode(part));
                    }
                });
                node.parentNode.replaceChild(fragment, node);
            }
        });
    };

    // ==========================================================================
    // ACOES NAS LINHAS
    // ==========================================================================

    InteractiveTable.prototype._initRowActions = function() {
        var self = this;

        // Click na linha (exceto em links e botoes)
        this.tbody.addEventListener('click', function(e) {
            var row = e.target.closest('tr');
            if (!row) return;

            // Ignorar clicks em links e botoes
            if (e.target.closest('a, button, .row-actions')) return;

            var href = row.dataset.href;
            if (href) {
                window.location.href = href;
            }
        });

        // Double-click para acao primaria
        this.tbody.addEventListener('dblclick', function(e) {
            var row = e.target.closest('tr');
            if (!row) return;

            var primaryAction = row.querySelector('.row-action-btn[data-primary]');
            if (primaryAction) {
                primaryAction.click();
            }
        });

        // Keyboard navigation
        this.tbody.addEventListener('keydown', function(e) {
            var row = document.activeElement.closest('tr');
            if (!row) return;

            if (e.key === 'Enter') {
                var href = row.dataset.href;
                if (href) {
                    window.location.href = href;
                }
            }
        });

        // Tornar rows focusaveis se tiverem href
        this.rows.forEach(function(row) {
            if (row.dataset.href) {
                row.setAttribute('tabindex', '0');
                row.style.cursor = 'pointer';
            }
        });
    };

    // ==========================================================================
    // UTILIDADES
    // ==========================================================================

    InteractiveTable.prototype._renderRows = function(rows) {
        if (!this.tbody) return;

        // Limpar tbody
        while (this.tbody.firstChild) {
            this.tbody.removeChild(this.tbody.firstChild);
        }

        // Adicionar rows
        var fragment = document.createDocumentFragment();
        rows.forEach(function(row) {
            fragment.appendChild(row);
        });
        this.tbody.appendChild(fragment);

        // Mostrar empty state se necessario
        this._toggleEmptyState(rows.length === 0);
    };

    InteractiveTable.prototype._toggleEmptyState = function(show) {
        var existingEmpty = this.container.querySelector('.table-interactive__empty-search');

        if (show) {
            this.table.style.display = 'none';
            if (!existingEmpty) {
                var emptyDiv = document.createElement('div');
                emptyDiv.className = 'table-interactive__empty table-interactive__empty-search';
                emptyDiv.innerHTML = '<div class="table-interactive__empty-icon"><i class="fas fa-search"></i></div>' +
                    '<p class="table-interactive__empty-title">Nenhum resultado</p>' +
                    '<p class="table-interactive__empty-text">Tente ajustar os filtros ou termo de busca</p>';
                this.table.parentNode.insertBefore(emptyDiv, this.table.nextSibling);
            }
        } else {
            this.table.style.display = '';
            if (existingEmpty) {
                existingEmpty.remove();
            }
        }
    };

    InteractiveTable.prototype._updateResultsCount = function() {
        if (!this.resultsCount) return;

        var visible = this.rows.length;
        var total = this.originalRows.length;

        if (visible === total) {
            this.resultsCount.textContent = total + ' registro' + (total !== 1 ? 's' : '');
        } else {
            this.resultsCount.textContent = visible + ' de ' + total;
        }
    };

    // ==========================================================================
    // API PUBLICA
    // ==========================================================================

    InteractiveTable.prototype.refresh = function() {
        this.rows = Array.from(this.tbody.querySelectorAll('tr'));
        this.originalRows = this.rows.slice();
        this.currentSort = { column: null, direction: null };
        this.currentFilter = null;
        this._updateResultsCount();
    };

    InteractiveTable.prototype.setLoading = function(loading) {
        this.container.classList.toggle('is-loading', loading);
    };

    // ==========================================================================
    // INICIALIZACAO
    // ==========================================================================

    function initInteractiveTables() {
        document.querySelectorAll('.table-interactive').forEach(function(container) {
            if (!container._interactiveTable) {
                new InteractiveTable(container);
            }
        });
    }

    // Inicializar quando DOM estiver pronto
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initInteractiveTables);
    } else {
        initInteractiveTables();
    }

    // Re-inicializar apos HTMX swap
    document.body.addEventListener('htmx:afterSwap', function(event) {
        if (event.detail && event.detail.target) {
            event.detail.target.querySelectorAll('.table-interactive').forEach(function(container) {
                if (!container._interactiveTable) {
                    new InteractiveTable(container);
                }
            });
        }
    });

    // Expor globalmente
    window.InteractiveTable = InteractiveTable;
    window.initInteractiveTables = initInteractiveTables;

})();
