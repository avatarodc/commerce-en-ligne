package com.groupeisi.company.constants;

/**
 * Constantes de messages liés au domaine Vente.
 * Tous les messages affichés dans les services, logs et exceptions
 * doivent être définis ici — aucun texte en dur dans le code métier.
 */
public final class VenteMessages {

    private VenteMessages() {
        // Classe utilitaire — instanciation interdite
    }

    // ── Messages de log ────────────────────────────────────────

    public static final String LOG_FIND_ALL            = "Récupération de toutes les ventes";
    public static final String LOG_FIND_ALL_RESULT     = "{} vente(s) trouvée(s)";
    public static final String LOG_FIND_BY_ID          = "Recherche de la vente avec l'id : {}";
    public static final String LOG_FIND_BY_PRODUIT     = "Récupération des ventes pour le produit id : {}";
    public static final String LOG_SAVE                = "Enregistrement d'une vente pour le produit id : {}";
    public static final String LOG_SAVE_SUCCESS        = "Vente enregistrée. Id : {}. Nouveau stock de '{}' : {}";
    public static final String LOG_DELETE              = "Suppression de la vente avec l'id : {}";
    public static final String LOG_DELETE_SUCCESS      = "Vente supprimée avec succès. Id : {}";

    // ── Messages d'erreur ──────────────────────────────────────

    public static final String ERR_NOT_FOUND           = "Vente avec l'id %d introuvable";
    public static final String ERR_PRODUIT_NOT_FOUND   = "Impossible d'enregistrer la vente : produit avec l'id %d introuvable";
    public static final String ERR_STOCK_INSUFFISANT   = "Stock insuffisant pour '%s'. Disponible : %.2f, demandé : %.2f";
}
