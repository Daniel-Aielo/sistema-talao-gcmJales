/**
 * MVPGCM - Sidebar Component
 * Controle da navegacao lateral
 */

const Sidebar = {
    sidebar: null,
    toggle: null,
    overlay: null,

    /**
     * Inicializa o sidebar
     */
    init() {
        this.sidebar = document.querySelector('.sidebar');
        this.toggle = document.querySelector('.sidebar-toggle');

        if (!this.sidebar) return;

        // Criar overlay para mobile
        this.createOverlay();

        // Evento de toggle
        if (this.toggle) {
            this.toggle.addEventListener('click', (e) => {
                e.preventDefault();
                this.toggleSidebar();
            });
        }

        // Fechar ao clicar no overlay
        if (this.overlay) {
            this.overlay.addEventListener('click', () => {
                this.closeSidebar();
            });
        }

        // Fechar com tecla Escape
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && this.sidebar.classList.contains('open')) {
                this.closeSidebar();
            }
        });

        // Inicializar submenus
        this.initSubmenus();

        // Restaurar estado do submenu ativo
        this.restoreActiveSubmenu();
    },

    /**
     * Cria overlay para mobile
     */
    createOverlay() {
        if (document.querySelector('.sidebar-overlay')) {
            this.overlay = document.querySelector('.sidebar-overlay');
            return;
        }

        this.overlay = document.createElement('div');
        this.overlay.className = 'sidebar-overlay';
        this.overlay.style.cssText = `
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.5);
            z-index: 999;
            opacity: 0;
            transition: opacity 0.3s ease;
        `;
        document.body.appendChild(this.overlay);
    },

    /**
     * Toggle do sidebar
     */
    toggleSidebar() {
        if (this.sidebar.classList.contains('open')) {
            this.closeSidebar();
        } else {
            this.openSidebar();
        }
    },

    /**
     * Abre o sidebar
     */
    openSidebar() {
        this.sidebar.classList.add('open');
        if (this.overlay) {
            this.overlay.style.display = 'block';
            setTimeout(() => {
                this.overlay.style.opacity = '1';
            }, 10);
        }
        document.body.style.overflow = 'hidden';

        // Focus no primeiro link para acessibilidade
        const firstLink = this.sidebar.querySelector('a');
        if (firstLink) firstLink.focus();
    },

    /**
     * Fecha o sidebar
     */
    closeSidebar() {
        this.sidebar.classList.remove('open');
        if (this.overlay) {
            this.overlay.style.opacity = '0';
            setTimeout(() => {
                this.overlay.style.display = 'none';
            }, 300);
        }
        document.body.style.overflow = '';

        // Retornar foco ao toggle
        if (this.toggle) this.toggle.focus();
    },

    /**
     * Inicializa submenus dropdown
     */
    initSubmenus() {
        const submenuToggles = this.sidebar.querySelectorAll('.submenu-toggle');

        submenuToggles.forEach(toggle => {
            toggle.addEventListener('click', (e) => {
                e.preventDefault();
                const parent = toggle.parentElement;

                // Fechar outros submenus (accordion behavior)
                const siblings = parent.parentElement.querySelectorAll('.has-submenu.open');
                siblings.forEach(sibling => {
                    if (sibling !== parent) {
                        sibling.classList.remove('open');
                    }
                });

                // Toggle do submenu atual
                parent.classList.toggle('open');

                // Salvar estado
                this.saveSubmenuState();
            });

            // Suporte a teclado
            toggle.addEventListener('keydown', (e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    toggle.click();
                }
            });
        });
    },

    /**
     * Restaura submenu ativo baseado na URL atual
     */
    restoreActiveSubmenu() {
        const currentPath = window.location.pathname;

        // Encontrar link ativo
        const activeLink = this.sidebar.querySelector(`a[href="${currentPath}"]`);
        if (!activeLink) return;

        // Se esta dentro de um submenu, abri-lo
        const submenu = activeLink.closest('.submenu');
        if (submenu) {
            const parent = submenu.closest('.has-submenu');
            if (parent) {
                parent.classList.add('open');
            }
        }
    },

    /**
     * Salva estado dos submenus no sessionStorage
     */
    saveSubmenuState() {
        const openSubmenus = [];
        this.sidebar.querySelectorAll('.has-submenu.open').forEach((el, index) => {
            openSubmenus.push(index);
        });
        sessionStorage.setItem('openSubmenus', JSON.stringify(openSubmenus));
    },

    /**
     * Restaura estado dos submenus do sessionStorage
     */
    restoreSubmenuState() {
        const saved = sessionStorage.getItem('openSubmenus');
        if (!saved) return;

        try {
            const openSubmenus = JSON.parse(saved);
            const submenus = this.sidebar.querySelectorAll('.has-submenu');
            openSubmenus.forEach(index => {
                if (submenus[index]) {
                    submenus[index].classList.add('open');
                }
            });
        } catch (e) {
            console.error('Error restoring submenu state:', e);
        }
    }
};

// Auto-inicializar
document.addEventListener('DOMContentLoaded', () => Sidebar.init());

// Exportar para uso global
window.Sidebar = Sidebar;
