package com.groupeisi.company.exception.handler;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Structure de réponse d'erreur retournée par l'API.
 * Format uniforme pour toutes les erreurs.
 */
@Getter
@Builder
public class ApiError {

    private String code;
    private String message;
    private int status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
}
