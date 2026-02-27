/**
 * MVPGCM - Sidebar Component
 * Controle da navegacao lateral
 */

(function() {
    'use strict';

    const sidebar = document.querySelector('.sidebar');
    if (!sidebar) return;

    const toggleBtn = document.querySelector('.sidebar-toggle');
    const closeBtn = document.querySelector('.sidebar-close');

    // Criar overlay
    let overlay = document.querySelector('.sidebar-overlay');
    if (!overlay) {
        overlay = document.createElement('div');
        overlay.className = 'sidebar-overlay';
        document.body.appendChild(overlay);
    }

    // Verificar mobile
    const isMobile = () => window.innerWidth <= 992;

    // Funcoes
    function openMobile() {
        sidebar.classList.add('open');
        sidebar.classList.remove('collapsed');
        overlay.classList.add('active');
        document.body.style.overflow = 'hidden';
    }

    function closeMobile() {
        sidebar.classList.remove('open');
        overlay.classList.remove('active');
        document.body.style.overflow = '';
    }

    function toggleCollapse() {
        sidebar.classList.toggle('collapsed');
        const isCollapsed = sidebar.classList.contains('collapsed');
        localStorage.setItem('sidebarCollapsed', isCollapsed);

        if (closeBtn) {
            const icon = closeBtn.querySelector('i');
            if (icon) {
                icon.className = isCollapsed ? 'fas fa-chevron-right' : 'fas fa-chevron-left';
            }
        }
    }

    // Restaurar estado
    if (!isMobile() && localStorage.getItem('sidebarCollapsed') === 'true') {
        sidebar.classList.add('collapsed');
        if (closeBtn) {
            const icon = closeBtn.querySelector('i');
            if (icon) icon.className = 'fas fa-chevron-right';
        }
    }

    // USAR ONCLICK DIRETO (evita multiplos listeners)
    if (toggleBtn) {
        toggleBtn.onclick = function(e) {
            e.preventDefault();
            if (isMobile()) {
                sidebar.classList.contains('open') ? closeMobile() : openMobile();
            } else {
                toggleCollapse();
            }
        };
    }

    if (closeBtn) {
        closeBtn.onclick = function(e) {
            e.preventDefault();
            if (isMobile()) {
                closeMobile();
            } else {
                toggleCollapse();
            }
        };
    }

    overlay.onclick = closeMobile;

    // Escape
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape' && isMobile() && sidebar.classList.contains('open')) {
            closeMobile();
        }
    });

    // Submenus
    sidebar.querySelectorAll('.submenu-toggle').forEach(function(toggle) {
        toggle.onclick = function(e) {
            e.preventDefault();
            const parent = toggle.parentElement;
            sidebar.querySelectorAll('.has-submenu.open').forEach(function(item) {
                if (item !== parent) item.classList.remove('open');
            });
            parent.classList.toggle('open');
        };
    });

    // Abrir submenu ativo
    const currentPath = window.location.pathname;
    const activeLink = sidebar.querySelector('a[href="' + currentPath + '"]');
    if (activeLink) {
        const submenu = activeLink.closest('.submenu');
        if (submenu) {
            const parent = submenu.closest('.has-submenu');
            if (parent) parent.classList.add('open');
        }
    }

})();
