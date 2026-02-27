package com.demo.MVPGCM.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementacao do validador de CPF brasileiro.
 * Valida o formato e calcula os digitos verificadores.
 */
public class CPFValidator implements ConstraintValidator<CPF, String> {

    @Override
    public void initialize(CPF constraintAnnotation) {
        // Nada a inicializar
    }

    @Override
    public boolean isValid(String cpf, ConstraintValidatorContext context) {
        // Campo vazio ou null e considerado valido
        // Use @NotBlank se o campo for obrigatorio
        if (cpf == null || cpf.trim().isEmpty()) {
            return true;
        }

        // Remove caracteres nao numericos
        String cpfNumeros = cpf.replaceAll("[^0-9]", "");

        // Deve ter 11 digitos
        if (cpfNumeros.length() != 11) {
            return false;
        }

        // Verifica se todos os digitos sao iguais (CPF invalido)
        if (cpfNumeros.matches("(\\d)\\1{10}")) {
            return false;
        }

        // Calcula primeiro digito verificador
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpfNumeros.charAt(i)) * (10 - i);
        }
        int primeiroDigito = 11 - (soma % 11);
        if (primeiroDigito > 9) {
            primeiroDigito = 0;
        }

        // Verifica primeiro digito
        if (Character.getNumericValue(cpfNumeros.charAt(9)) != primeiroDigito) {
            return false;
        }

        // Calcula segundo digito verificador
        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpfNumeros.charAt(i)) * (11 - i);
        }
        int segundoDigito = 11 - (soma % 11);
        if (segundoDigito > 9) {
            segundoDigito = 0;
        }

        // Verifica segundo digito
        return Character.getNumericValue(cpfNumeros.charAt(10)) == segundoDigito;
    }
}
