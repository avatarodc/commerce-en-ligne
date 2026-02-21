package com.groupeisi.company.exception.handler;

import com.groupeisi.company.exception.BusinessException;
import com.groupeisi.company.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Gestionnaire global des exceptions — intercepte toutes les erreurs
 * et les transforme en réponses HTTP structurées via {@link ApiError}.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Gère les ressources introuvables (404).
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.warn("[{}] {}", ex.getErrorCode().getCode(), ex.getMessage());

        ApiError error = ApiError.builder()
                .code(ex.getErrorCode().getCode())
                .message(ex.getMessage())
                .status(ex.getErrorCode().getHttpStatus().value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getErrorCode().getHttpStatus()).body(error);
    }

    /**
     * Gère les violations de règles métier (409 / 422).
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(BusinessException ex) {
        log.warn("[{}] {}", ex.getErrorCode().getCode(), ex.getMessage());

        ApiError error = ApiError.builder()
                .code(ex.getErrorCode().getCode())
                .message(ex.getMessage())
                .status(ex.getErrorCode().getHttpStatus().value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getErrorCode().getHttpStatus()).body(error);
    }

    /**
     * Gère les erreurs de validation des DTOs (@Valid) → 400.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        log.warn("[VALIDATION_ERROR] {}", details);

        ApiError error = ApiError.builder()
                .code("VALIDATION_ERROR")
                .message(details)
                .status(400)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Filet de sécurité — capture toute exception non prévue → 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex) {
        log.error("[INTERNAL_ERROR] Une erreur inattendue s'est produite", ex);

        ApiError error = ApiError.builder()
                .code("INTERNAL_ERROR")
                .message("Une erreur interne s'est produite. Veuillez réessayer.")
                .status(500)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.internalServerError().body(error);
    }
}
