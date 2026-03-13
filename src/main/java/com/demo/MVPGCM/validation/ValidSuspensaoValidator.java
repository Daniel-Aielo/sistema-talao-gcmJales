package com.demo.MVPGCM.validation;

import com.demo.MVPGCM.modules.corregedoria.model.Penalidade;
import com.demo.MVPGCM.modules.corregedoria.model.TipoPenalidade;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validador que garante que penalidades do tipo SUSPENSAO
 * tenham o numero de dias definido (entre 1 e 90).
 */
public class ValidSuspensaoValidator implements ConstraintValidator<ValidSuspensao, Penalidade> {

    @Override
    public void initialize(ValidSuspensao constraintAnnotation) {
        // Nada a inicializar
    }

    @Override
    public boolean isValid(Penalidade penalidade, ConstraintValidatorContext context) {
        if (penalidade == null) {
            return true;
        }

        // Se o tipo e SUSPENSAO, deve ter diasSuspensao definido
        if (penalidade.getTipo() == TipoPenalidade.SUSPENSAO) {
            if (penalidade.getDiasSuspensao() == null || penalidade.getDiasSuspensao() < 1) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "Suspensao deve ter numero de dias definido (minimo 1)")
                    .addPropertyNode("diasSuspensao")
                    .addConstraintViolation();
                return false;
            }

            // Valida datas de suspensao se fornecidas
            if (penalidade.getDataInicioSuspensao() != null && penalidade.getDataFimSuspensao() != null) {
                if (penalidade.getDataFimSuspensao().isBefore(penalidade.getDataInicioSuspensao())) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(
                        "Data fim da suspensao deve ser posterior a data de inicio")
                        .addPropertyNode("dataFimSuspensao")
                        .addConstraintViolation();
                    return false;
                }
            }
        }

        return true;
    }
}
