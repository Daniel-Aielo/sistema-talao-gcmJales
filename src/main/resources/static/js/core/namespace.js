/**
 * ==========================================================================
 * MVPGCM - Namespace Global
 * Inicializa o namespace principal do sistema
 *
 * Este arquivo DEVE ser carregado PRIMEIRO, antes de todos os outros modulos.
 * ==========================================================================
 */

(function() {
    'use strict';

    // Cria namespace global se nao existir
    window.MVPGCM = window.MVPGCM || {
        // Versao do sistema
        version: '2.0.0',

        // Modulos core (utils, toast, loading, validation, etc)
        core: {},

        // Componentes (modal, sidebar, filters)
        components: {},

        // Utilitarios
        utils: {},

        // Configuracoes globais
        config: {
            debug: false,
            apiBaseUrl: '',
            csrfToken: null
        },

        /**
         * Registra um modulo no namespace
         * @param {string} type - Tipo: 'core', 'components', ou 'utils'
         * @param {string} name - Nome do modulo
         * @param {object} module - Objeto do modulo
         */
        register: function(type, name, module) {
            if (this[type]) {
                this[type][name] = module;
            }
            // Manter compatibilidade com window.ModuleName
            window[name] = module;
        },

        /**
         * Obtem um modulo do namespace
         * @param {string} path - Caminho como 'core.Toast' ou 'components.Modal'
         * @returns {object|null}
         */
        get: function(path) {
            var parts = path.split('.');
            var current = this;
            for (var i = 0; i < parts.length; i++) {
                if (current[parts[i]]) {
                    current = current[parts[i]];
                } else {
                    return null;
                }
            }
            return current;
        },

        /**
         * Inicializa todos os modulos registrados que tem metodo init()
         */
        initAll: function() {
            var self = this;
            ['core', 'components', 'utils'].forEach(function(type) {
                Object.keys(self[type]).forEach(function(name) {
                    var module = self[type][name];
                    if (module && typeof module.init === 'function') {
                        try {
                            module.init();
                        } catch (e) {
                            console.error('[MVPGCM] Erro ao inicializar ' + type + '.' + name + ':', e);
                        }
                    }
                });
            });
        }
    };

    // Log de inicializacao em modo debug
    if (window.MVPGCM.config.debug) {
        console.log('[MVPGCM] Namespace inicializado v' + window.MVPGCM.version);
    }

})();
