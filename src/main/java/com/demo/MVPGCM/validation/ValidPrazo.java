package com.demo.MVPGCM.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validador para garantir que o prazo seja posterior a data de inicio.
 * Aplicavel a entidades com campos de data de inicio e prazo.
 */
@Documented
@Constraint(validatedBy = ValidPrazoValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPrazo {

    String message() default "Prazo deve ser posterior a data de inicio";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * Nome do campo de data de inicio.
     */
    String dataInicio();

    /**
     * Nome do campo de prazo.
     */
    String prazo();
}
