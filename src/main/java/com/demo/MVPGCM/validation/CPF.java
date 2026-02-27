package com.demo.MVPGCM.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validador customizado para CPF brasileiro.
 * Valida o formato e os digitos verificadores.
 *
 * Aceita CPF no formato XXX.XXX.XXX-XX ou apenas numeros.
 * Campo null ou vazio e considerado valido (use @NotBlank se obrigatorio).
 */
@Documented
@Constraint(validatedBy = CPFValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface CPF {

    String message() default "CPF invalido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
