package com.demo.MVPGCM.validation;

import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.TipoDenuncia;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validador que garante que denuncias nao anonimas tenham
 * dados do denunciante informados.
 *
 * Para denuncias EXTERNA ou INTERNA, o nome do denunciante e obrigatorio.
 * Para denuncias ANONIMA, os dados do denunciante sao opcionais.
 */
public class ValidDenuncianteValidator implements ConstraintValidator<ValidDenunciante, Denuncia> {

    @Override
    public void initialize(ValidDenunciante constraintAnnotation) {
        // Nada a inicializar
    }

    @Override
    public boolean isValid(Denuncia denuncia, ConstraintValidatorContext context) {
        if (denuncia == null) {
            return true;
        }

        // Se e anonima, nao precisa validar denunciante
        if (denuncia.getTipo() == TipoDenuncia.ANONIMA) {
            return true;
        }

        // Se nao e anonima, precisa ter nome do denunciante
        if (denuncia.getTipo() != null &&
            (denuncia.getDenuncianteNome() == null || denuncia.getDenuncianteNome().trim().isEmpty())) {

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                "Denuncia " + denuncia.getTipo().getDescricao().toLowerCase() +
                " deve ter nome do denunciante informado")
                .addPropertyNode("denuncianteNome")
                .addConstraintViolation();
            return false;
        }

        return true;
    }
}
