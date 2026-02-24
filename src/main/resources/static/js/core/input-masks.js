/**
 * MVPGCM - Input Masks
 * Mascaras de input para campos brasileiros
 */

const InputMasks = {
    /**
     * Inicializa mascaras nos inputs
     * @param {HTMLElement} container - Container (default: document)
     */
    init(container = document) {
        // CPF
        container.querySelectorAll('[data-mask="cpf"]').forEach(input => {
            this.applyMask(input, this.cpfMask);
        });

        // CNPJ
        container.querySelectorAll('[data-mask="cnpj"]').forEach(input => {
            this.applyMask(input, this.cnpjMask);
        });

        // CPF ou CNPJ
        container.querySelectorAll('[data-mask="cpf-cnpj"]').forEach(input => {
            this.applyMask(input, this.cpfCnpjMask);
        });

        // Telefone
        container.querySelectorAll('[data-mask="telefone"], [data-mask="phone"]').forEach(input => {
            this.applyMask(input, this.telefoneMask);
        });

        // CEP
        container.querySelectorAll('[data-mask="cep"]').forEach(input => {
            this.applyMask(input, this.cepMask);
            // Auto-busca endereco
            if (input.dataset.cepAutofill !== 'false') {
                this.setupCepAutofill(input);
            }
        });

        // Data
        container.querySelectorAll('[data-mask="data"], [data-mask="date"]').forEach(input => {
            this.applyMask(input, this.dataMask);
        });

        // Placa de veiculo
        container.querySelectorAll('[data-mask="placa"]').forEach(input => {
            this.applyMask(input, this.placaMask);
        });

        // Numero (apenas digitos)
        container.querySelectorAll('[data-mask="numero"], [data-mask="number"]').forEach(input => {
            this.applyMask(input, this.numeroMask);
        });

        // Dinheiro
        container.querySelectorAll('[data-mask="dinheiro"], [data-mask="money"]').forEach(input => {
            this.applyMask(input, this.dinheiroMask);
        });
    },

    /**
     * Aplica mascara a um input
     * @param {HTMLInputElement} input - Input element
     * @param {Function} maskFn - Funcao de mascara
     */
    applyMask(input, maskFn) {
        input.addEventListener('input', (e) => {
            e.target.value = maskFn(e.target.value);
        });

        // Aplicar mascara no valor inicial
        if (input.value) {
            input.value = maskFn(input.value);
        }
    },

    /**
     * Mascara de CPF: 000.000.000-00
     */
    cpfMask(value) {
        return value
            .replace(/\D/g, '')
            .replace(/(\d{3})(\d)/, '$1.$2')
            .replace(/(\d{3})(\d)/, '$1.$2')
            .replace(/(\d{3})(\d{1,2})/, '$1-$2')
            .replace(/(-\d{2})\d+?$/, '$1');
    },

    /**
     * Mascara de CNPJ: 00.000.000/0000-00
     */
    cnpjMask(value) {
        return value
            .replace(/\D/g, '')
            .replace(/(\d{2})(\d)/, '$1.$2')
            .replace(/(\d{3})(\d)/, '$1.$2')
            .replace(/(\d{3})(\d)/, '$1/$2')
            .replace(/(\d{4})(\d)/, '$1-$2')
            .replace(/(-\d{2})\d+?$/, '$1');
    },

    /**
     * Mascara de CPF ou CNPJ (detecta automaticamente)
     */
    cpfCnpjMask(value) {
        const digits = value.replace(/\D/g, '');
        if (digits.length <= 11) {
            return InputMasks.cpfMask(value);
        }
        return InputMasks.cnpjMask(value);
    },

    /**
     * Mascara de telefone: (00) 00000-0000 ou (00) 0000-0000
     */
    telefoneMask(value) {
        const digits = value.replace(/\D/g, '');
        if (digits.length <= 10) {
            return digits
                .replace(/(\d{2})(\d)/, '($1) $2')
                .replace(/(\d{4})(\d)/, '$1-$2')
                .replace(/(-\d{4})\d+?$/, '$1');
        }
        return digits
            .replace(/(\d{2})(\d)/, '($1) $2')
            .replace(/(\d{5})(\d)/, '$1-$2')
            .replace(/(-\d{4})\d+?$/, '$1');
    },

    /**
     * Mascara de CEP: 00000-000
     */
    cepMask(value) {
        return value
            .replace(/\D/g, '')
            .replace(/(\d{5})(\d)/, '$1-$2')
            .replace(/(-\d{3})\d+?$/, '$1');
    },

    /**
     * Mascara de data: 00/00/0000
     */
    dataMask(value) {
        return value
            .replace(/\D/g, '')
            .replace(/(\d{2})(\d)/, '$1/$2')
            .replace(/(\d{2})(\d)/, '$1/$2')
            .replace(/(\/\d{4})\d+?$/, '$1');
    },

    /**
     * Mascara de placa: AAA-0000 ou AAA0A00 (Mercosul)
     */
    placaMask(value) {
        value = value.toUpperCase();
        // Remove caracteres invalidos
        value = value.replace(/[^A-Z0-9]/g, '');

        if (value.length <= 3) {
            return value.replace(/[^A-Z]/g, '');
        }

        const letters = value.substring(0, 3).replace(/[^A-Z]/g, '');
        const rest = value.substring(3);

        // Formato Mercosul: AAA0A00
        if (rest.length >= 2 && /[A-Z]/.test(rest[1])) {
            return letters + rest.substring(0, 4).replace(/[^A-Z0-9]/g, '');
        }

        // Formato antigo: AAA-0000
        return letters + '-' + rest.substring(0, 4).replace(/\D/g, '');
    },

    /**
     * Apenas numeros
     */
    numeroMask(value) {
        return value.replace(/\D/g, '');
    },

    /**
     * Mascara de dinheiro: R$ 0.000,00
     */
    dinheiroMask(value) {
        let v = value.replace(/\D/g, '');
        v = (v / 100).toFixed(2).toString();
        v = v.replace('.', ',');
        v = v.replace(/(\d)(?=(\d{3})+(?!\d))/g, '$1.');
        return 'R$ ' + v;
    },

    /**
     * Configura auto-preenchimento de endereco via CEP
     * @param {HTMLInputElement} cepInput - Input de CEP
     */
    setupCepAutofill(cepInput) {
        cepInput.addEventListener('blur', async () => {
            const cep = cepInput.value.replace(/\D/g, '');
            if (cep.length !== 8) return;

            try {
                const response = await fetch(`https://viacep.com.br/ws/${cep}/json/`);
                const data = await response.json();

                if (data.erro) {
                    if (typeof Toast !== 'undefined') {
                        Toast.warning('CEP nao encontrado');
                    }
                    return;
                }

                // Preencher campos relacionados
                const form = cepInput.closest('form');
                if (!form) return;

                const fields = {
                    'logradouro': data.logradouro,
                    'endereco': data.logradouro,
                    'rua': data.logradouro,
                    'bairro': data.bairro,
                    'cidade': data.localidade,
                    'municipio': data.localidade,
                    'uf': data.uf,
                    'estado': data.uf
                };

                Object.entries(fields).forEach(([name, value]) => {
                    const input = form.querySelector(`[name="${name}"], [name*="${name}"]`);
                    if (input && value) {
                        input.value = value;
                        input.dispatchEvent(new Event('change'));
                    }
                });

                // Focar no campo de numero
                const numeroInput = form.querySelector('[name="numero"]');
                if (numeroInput) numeroInput.focus();

            } catch (error) {
                console.error('Erro ao buscar CEP:', error);
            }
        });
    },

    /**
     * Valida CPF
     * @param {string} cpf - CPF (com ou sem mascara)
     * @returns {boolean} - Valido
     */
    validarCPF(cpf) {
        cpf = cpf.replace(/\D/g, '');
        if (cpf.length !== 11 || /^(\d)\1+$/.test(cpf)) return false;

        let soma = 0;
        for (let i = 0; i < 9; i++) soma += parseInt(cpf[i]) * (10 - i);
        let resto = (soma * 10) % 11;
        if (resto === 10 || resto === 11) resto = 0;
        if (resto !== parseInt(cpf[9])) return false;

        soma = 0;
        for (let i = 0; i < 10; i++) soma += parseInt(cpf[i]) * (11 - i);
        resto = (soma * 10) % 11;
        if (resto === 10 || resto === 11) resto = 0;

        return resto === parseInt(cpf[10]);
    },

    /**
     * Valida CNPJ
     * @param {string} cnpj - CNPJ (com ou sem mascara)
     * @returns {boolean} - Valido
     */
    validarCNPJ(cnpj) {
        cnpj = cnpj.replace(/\D/g, '');
        if (cnpj.length !== 14 || /^(\d)\1+$/.test(cnpj)) return false;

        let tamanho = cnpj.length - 2;
        let numeros = cnpj.substring(0, tamanho);
        let digitos = cnpj.substring(tamanho);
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
    }
};

// Auto-inicializar
document.addEventListener('DOMContentLoaded', () => InputMasks.init());

// Exportar para uso global
window.InputMasks = InputMasks;
