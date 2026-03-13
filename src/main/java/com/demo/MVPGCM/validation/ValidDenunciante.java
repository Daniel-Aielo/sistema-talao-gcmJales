package com.demo.MVPGCM.validation;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validador para garantir que denuncias nao anonimas tenham
 * dados do denunciante informados.
 */
@Documented
@Constraint(validatedBy = ValidDenuncianteValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDenunciante {

    String message() default "Denuncia nao anonima deve ter nome do denunciante informado";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
