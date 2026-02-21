package com.groupeisi.company.exception;

import lombok.Getter;

/**
 * Exception levée pour toute violation de règle métier.
 * Porte un {@link ErrorCode} pour identifier précisément l'erreur.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
