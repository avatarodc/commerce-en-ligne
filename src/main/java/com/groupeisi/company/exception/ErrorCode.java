package com.groupeisi.company.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Codes d'erreur centralisés de l'application.
 * Chaque code est associé à un statut HTTP et un message par défaut.
 */
@Getter
public enum ErrorCode {

    // ── Produit ────────────────────────────────────────────────
    PRODUIT_NOT_FOUND           (HttpStatus.NOT_FOUND,            "PROD_001"),
    PRODUIT_REF_ALREADY_EXISTS  (HttpStatus.CONFLICT,             "PROD_002"),
    PRODUIT_REF_NOT_FOUND       (HttpStatus.NOT_FOUND,            "PROD_003"),

    // ── Achat ──────────────────────────────────────────────────
    ACHAT_NOT_FOUND             (HttpStatus.NOT_FOUND,            "ACHAT_001"),
    ACHAT_PRODUIT_NOT_FOUND     (HttpStatus.NOT_FOUND,            "ACHAT_002"),

    // ── Vente ──────────────────────────────────────────────────
    VENTE_NOT_FOUND             (HttpStatus.NOT_FOUND,            "VENTE_001"),
    VENTE_PRODUIT_NOT_FOUND     (HttpStatus.NOT_FOUND,            "VENTE_002"),
    VENTE_STOCK_INSUFFISANT     (HttpStatus.UNPROCESSABLE_ENTITY, "VENTE_003");

    private final HttpStatus httpStatus;
    private final String code;

    ErrorCode(HttpStatus httpStatus, String code) {
        this.httpStatus = httpStatus;
        this.code = code;
    }
}
