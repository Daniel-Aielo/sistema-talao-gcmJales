package com.demo.MVPGCM.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Validador generico para verificar que prazo e posterior a data de inicio.
 * Funciona com campos LocalDate ou LocalDateTime.
 */
public class ValidPrazoValidator implements ConstraintValidator<ValidPrazo, Object> {

    private String dataInicioField;
    private String prazoField;
    private String message;

    @Override
    public void initialize(ValidPrazo constraintAnnotation) {
        this.dataInicioField = constraintAnnotation.dataInicio();
        this.prazoField = constraintAnnotation.prazo();
        this.message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object object, ConstraintValidatorContext context) {
        if (object == null) {
            return true;
        }

        try {
            BeanWrapper beanWrapper = new BeanWrapperImpl(object);
            Object dataInicioValue = beanWrapper.getPropertyValue(dataInicioField);
            Object prazoValue = beanWrapper.getPropertyValue(prazoField);

            // Se algum campo e nulo, considera valido
            // Use @NotNull separadamente se o campo for obrigatorio
            if (dataInicioValue == null || prazoValue == null) {
                return true;
            }

            LocalDate dataInicio = toLocalDate(dataInicioValue);
            LocalDate prazo = toLocalDate(prazoValue);

            if (dataInicio == null || prazo == null) {
                return true;
            }

            // Prazo deve ser igual ou posterior a data de inicio
            if (prazo.isBefore(dataInicio)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(prazoField)
                    .addConstraintViolation();
                return false;
            }

            return true;

        } catch (Exception e) {
            // Em caso de erro de reflexao, considera valido
            return true;
        }
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate) {
            return (LocalDate) value;
        } else if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).toLocalDate();
        }
        return null;
    }
}
