/**
 * MVPGCM - Form Validation System
 * Validação visual em tempo real para formulários
 */

const Validation = {
    /**
     * Regras de validação disponíveis
     */
    rules: {
        required: (value) => value.trim() !== '' ? null : 'Este campo é obrigatório',

        minLength: (value, param) => {
            if (!value) return null;
            return value.length >= parseInt(param) ? null : `Mínimo ${param} caracteres`;
        },

        maxLength: (value, param) => {
            if (!value) return null;
            return value.length <= parseInt(param) ? null : `Máximo ${param} caracteres`;
        },

        email: (value) => {
            if (!value) return null;
            return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value) ? null : 'Email inválido';
        },

        cpf: (value) => {
            if (!value) return null;
            return Validation.validarCPF(value) ? null : 'CPF inválido';
        },

        cnpj: (value) => {
            if (!value) return null;
            return Validation.validarCNPJ(value) ? null : 'CNPJ inválido';
        },

        phone: (value) => {
            if (!value) return null;
            const digits = value.replace(/\D/g, '');
            return digits.length >= 10 && digits.length <= 11 ? null : 'Telefone inválido';
        },

        date: (value) => {
            if (!value) return null;
            const date = new Date(value);
            return !isNaN(date.getTime()) ? null : 'Data inválida';
        },

        number: (value) => {
            if (!value) return null;
            return !isNaN(parseFloat(value)) ? null : 'Número inválido';
        },

        min: (value, param) => {
            if (!value) return null;
            return parseFloat(value) >= parseFloat(param) ? null : `Valor mínimo: ${param}`;
        },

        max: (value, param) => {
            if (!value) return null;
            return parseFloat(value) <= parseFloat(param) ? null : `Valor máximo: ${param}`;
        },

        pattern: (value, param) => {
            if (!value) return null;
            return new RegExp(param).test(value) ? null : 'Formato inválido';
        },

        match: (value, param, input) => {
            if (!value) return null;
            const otherInput = document.getElementById(param) || document.querySelector(`[name="${param}"]`);
            return otherInput && value === otherInput.value ? null : 'Os valores não conferem';
        }
    },

    /**
     * Inicializa o sistema de validação
     * @param {HTMLElement} container - Container (default: document)
     */
    init(container = document) {
        // Validar campos com data-validate no blur
        container.querySelectorAll('[data-validate]').forEach(input => {
            // Evitar multiplos listeners verificando flag
            if (input.dataset.validationInitialized) return;
            input.dataset.validationInitialized = 'true';

            input.addEventListener('blur', () => this.validateField(input));
            input.addEventListener('input', () => this.clearError(input));
        });

        // Validar formulários no submit
        container.querySelectorAll('form:not([novalidate])').forEach(form => {
            // Evitar multiplos listeners
            if (form.dataset.validationInitialized) return;
            form.dataset.validationInitialized = 'true';

            form.addEventListener('submit', (e) => this.validateForm(e, form));
        });
    },

    /**
     * Valida um campo individual
     * @param {HTMLInputElement} input - Campo a validar
     * @returns {boolean} - true se válido
     */
    validateField(input) {
        const rules = input.dataset.validate;
        if (!rules) return true;

        const ruleList = rules.split('|');
        const value = input.value;

        for (const rule of ruleList) {
            const [name, param] = rule.split(':');
            const validator = this.rules[name];

            if (!validator) {
                console.warn(`Validation: Regra "${name}" não encontrada`);
                continue;
            }

            const error = validator(value, param, input);
            if (error) {
                this.showError(input, error);
                return false;
            }
        }

        this.showSuccess(input);
        return true;
    },

    /**
     * Valida um formulário completo
     * @param {Event} e - Evento de submit
     * @param {HTMLFormElement} form - Formulário
     */
    validateForm(e, form) {
        const inputs = form.querySelectorAll('[data-validate]');
        let valid = true;
        let firstError = null;

        inputs.forEach(input => {
            if (!this.validateField(input)) {
                valid = false;
                if (!firstError) {
                    firstError = input;
                }
            }
        });

        if (!valid) {
            e.preventDefault();
            // Scroll para primeiro erro
            if (firstError) {
                firstError.scrollIntoView({ behavior: 'smooth', block: 'center' });
                setTimeout(() => firstError.focus(), 300);
            }
        }

        return valid;
    },

    /**
     * Exibe erro de validação
     * @param {HTMLInputElement} input - Campo
     * @param {string} message - Mensagem de erro
     */
    showError(input, message) {
        input.classList.remove('is-valid');
        input.classList.add('is-invalid');
        input.setAttribute('aria-invalid', 'true');

        // Buscar ou criar feedback div
        let feedback = input.parentElement.querySelector('.invalid-feedback');
        if (!feedback) {
            feedback = document.createElement('div');
            feedback.className = 'invalid-feedback';
            input.parentElement.appendChild(feedback);
        }
        feedback.textContent = message;
        feedback.style.display = 'block';

        // Associar feedback para acessibilidade
        const feedbackId = `${input.id || input.name}-error`;
        feedback.id = feedbackId;
        input.setAttribute('aria-describedby', feedbackId);
    },

    /**
     * Exibe estado de sucesso
     * @param {HTMLInputElement} input - Campo
     */
    showSuccess(input) {
        input.classList.remove('is-invalid');
        input.classList.add('is-valid');
        input.removeAttribute('aria-invalid');

        const feedback = input.parentElement.querySelector('.invalid-feedback');
        if (feedback) {
            feedback.style.display = 'none';
        }
    },

    /**
     * Limpa estado de validação
     * @param {HTMLInputElement} input - Campo
     */
    clearError(input) {
        // Remover classes apenas se tiver erro
        if (input.classList.contains('is-invalid')) {
            input.classList.remove('is-invalid');
            input.removeAttribute('aria-invalid');

            const feedback = input.parentElement.querySelector('.invalid-feedback');
            if (feedback) {
                feedback.style.display = 'none';
            }
        }
    },

    /**
     * Reseta validação de um formulário
     * @param {HTMLFormElement} form - Formulário
     */
    reset(form) {
        form.querySelectorAll('.is-valid, .is-invalid').forEach(input => {
            input.classList.remove('is-valid', 'is-invalid');
            input.removeAttribute('aria-invalid');
        });

        form.querySelectorAll('.invalid-feedback').forEach(feedback => {
            feedback.style.display = 'none';
        });
    },

    /**
     * Valida CPF
     * @param {string} cpf - CPF a validar
     * @returns {boolean}
     */
    validarCPF(cpf) {
        cpf = cpf.replace(/\D/g, '');

        if (cpf.length !== 11) return false;
        if (/^(\d)\1+$/.test(cpf)) return false;

        let soma = 0;
        for (let i = 0; i < 9; i++) {
            soma += parseInt(cpf[i]) * (10 - i);
        }
        let resto = (soma * 10) % 11;
        if (resto === 10 || resto === 11) resto = 0;
        if (resto !== parseInt(cpf[9])) return false;

        soma = 0;
        for (let i = 0; i < 10; i++) {
            soma += parseInt(cpf[i]) * (11 - i);
        }
        resto = (soma * 10) % 11;
        if (resto === 10 || resto === 11) resto = 0;

        return resto === parseInt(cpf[10]);
    },

    /**
     * Valida CNPJ
     * @param {string} cnpj - CNPJ a validar
     * @returns {boolean}
     */
    validarCNPJ(cnpj) {
        cnpj = cnpj.replace(/\D/g, '');

        if (cnpj.length !== 14) return false;
        if (/^(\d)\1+$/.test(cnpj)) return false;

        let tamanho = cnpj.length - 2;
        let numeros = cnpj.substring(0, tamanho);
        const digitos = cnpj.substring(tamanho);
        let soma = 0;
        let pos = tamanho - 7;

        for (let i = tamanho; i >= 1; i--) {
            soma += numeros.charAt(tamanho - i) * pos--;
            if (pos < 2) pos = 9;
        }

        let resultado = soma % 11 < 2 ? 0 : 11 - soma % 11;
        if (resultado !== parseInt(digitos.charAt(0))) return false;

        tamanho = tamanho + 1;
        numeros = cnpj.substring(0, tamanho);
        soma = 0;
        pos = tamanho - 7;

        for (let i = tamanho; i >= 1; i--) {
            soma += numeros.charAt(tamanho - i) * pos--;
            if (pos < 2) pos = 9;
        }

        resultado = soma % 11 < 2 ? 0 : 11 - soma % 11;
        return resultado === parseInt(digitos.charAt(1));
    },

    /**
     * Adiciona regra customizada
     * @param {string} name - Nome da regra
     * @param {Function} validator - Função validadora (value, param) => errorMsg | null
     */
    addRule(name, validator) {
        this.rules[name] = validator;
    }
};

// Auto-inicializar quando DOM estiver pronto
document.addEventListener('DOMContentLoaded', () => {
    Validation.init();
});

// Exportar para uso global
window.Validation = Validation;
