package com.demo.MVPGCM.config;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.exception.AccessDeniedException;
import com.demo.MVPGCM.exception.BusinessException;
import com.demo.MVPGCM.exception.ResourceNotFoundException;
import com.demo.MVPGCM.exception.ValidationException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // === ERROS DE VALIDACAO ===

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidationErrors(MethodArgumentNotValidException ex,
                                         RedirectAttributes redirectAttributes) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining("; "));

        logger.warn("Erro de validacao: {}", errors);
        redirectAttributes.addFlashAttribute("erro", "Dados invalidos: " + errors);
        return "redirect:/error";
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public String handleConstraintViolation(ConstraintViolationException ex,
                                            RedirectAttributes redirectAttributes) {
        String errors = ex.getConstraintViolations().stream()
            .map(v -> v.getPropertyPath() + ": " + v.getMessage())
            .collect(Collectors.joining("; "));

        logger.warn("Violacao de constraint: {}", errors);
        redirectAttributes.addFlashAttribute("erro", "Dados invalidos: " + errors);
        return "redirect:/error";
    }

    // === ERROS DE INTEGRIDADE DE DADOS ===

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(DataIntegrityViolationException ex,
                                                RedirectAttributes redirectAttributes) {
        String message = "Erro ao salvar dados";

        String exMessage = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";

        if (exMessage.contains("unique") || exMessage.contains("duplicate")) {
            if (exMessage.contains("matricula")) {
                message = "Ja existe um registro com esta matricula";
            } else if (exMessage.contains("login")) {
                message = "Ja existe um usuario com este login";
            } else if (exMessage.contains("placa")) {
                message = "Ja existe uma viatura com esta placa";
            } else if (exMessage.contains("cpf")) {
                message = "Ja existe um registro com este CPF";
            } else if (exMessage.contains("codigo")) {
                message = "Ja existe um registro com este codigo";
            } else {
                message = "Registro duplicado. Verifique os dados informados.";
            }
        } else if (exMessage.contains("foreign key") || exMessage.contains("referential")) {
            message = "Este registro esta sendo usado em outros lugares e nao pode ser alterado/excluido";
        }

        logger.warn("Erro de integridade de dados: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("erro", message);
        return "redirect:/error";
    }

    // === ERROS DE NEGOCIO CUSTOMIZADOS ===

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        logger.warn("Recurso nao encontrado: {}", ex.getMessage());
        model.addAttribute("erro", ex.getMessage());
        model.addAttribute("status", 404);
        return "error";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        logger.warn("Acesso negado: {}", ex.getMessage());
        model.addAttribute("erro", ex.getMessage());
        model.addAttribute("status", 403);
        return "error";
    }

    @ExceptionHandler(ValidationException.class)
    public String handleValidation(ValidationException ex,
                                   RedirectAttributes redirectAttributes) {
        logger.warn("Erro de validacao: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        return "redirect:/error";
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException ex,
                                          RedirectAttributes redirectAttributes) {
        logger.warn("Erro de negocio: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        return "redirect:/error";
    }

    // === ERROS DE NEGOCIO GENERICOS (RuntimeException) ===

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException ex,
                                         RedirectAttributes redirectAttributes) {
        String message = ex.getMessage();

        // Se for uma mensagem de negocio amigavel, mostra ela
        if (message != null && !message.contains("Exception") && message.length() < 200) {
            logger.warn("Erro de negocio: {}", message);
            redirectAttributes.addFlashAttribute("erro", message);
        } else {
            logger.error("Erro inesperado: ", ex);
            redirectAttributes.addFlashAttribute("erro", "Ocorreu um erro inesperado. Tente novamente.");
        }

        return "redirect:/error";
    }

    // === RECURSO NAO ENCONTRADO ===

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleResourceNotFound(NoResourceFoundException ex, Model model) {
        logger.warn("Recurso nao encontrado: {}", ex.getResourcePath());
        model.addAttribute("erro", "Pagina nao encontrada");
        model.addAttribute("status", 404);
        return "error";
    }

    // === ERRO GENERICO ===

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGenericException(Exception ex, Model model) {
        logger.error("Erro nao tratado: ", ex);
        model.addAttribute("erro", "Ocorreu um erro no sistema. Nossa equipe foi notificada.");
        model.addAttribute("status", 500);
        return "error";
    }
}
