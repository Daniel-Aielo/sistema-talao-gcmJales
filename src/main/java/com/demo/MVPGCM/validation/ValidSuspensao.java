package com.demo.MVPGCM.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validador para garantir que penalidades do tipo SUSPENSAO
 * tenham o numero de dias definido.
 */
@Documented
@Constraint(validatedBy = ValidSuspensaoValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSuspensao {

    String message() default "Penalidade de suspensao deve ter numero de dias definido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
