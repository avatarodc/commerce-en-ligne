package com.groupeisi.company.exception;

import lombok.Getter;

/**
 * Exception levée lorsqu'une ressource est introuvable en base de données.
 * Porte un {@link ErrorCode} pour identifier précisément la ressource manquante.
 */
@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final ErrorCode errorCode;

    public ResourceNotFoundException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
