package com.groupeisi.company.constants;

/**
 * Constantes de messages liés au domaine Produit.
 * Tous les messages affichés dans les services, logs et exceptions
 * doivent être définis ici — aucun texte en dur dans le code métier.
 */
public final class ProduitMessages {

    private ProduitMessages() {
        // Classe utilitaire — instanciation interdite
    }

    // ── Messages de log ────────────────────────────────────────

    public static final String LOG_FIND_ALL            = "Récupération de tous les produits";
    public static final String LOG_FIND_ALL_RESULT     = "{} produit(s) trouvé(s)";
    public static final String LOG_FIND_BY_ID          = "Recherche du produit avec l'id : {}";
    public static final String LOG_FIND_BY_ID_FOUND    = "Produit trouvé : {}";
    public static final String LOG_FIND_BY_REF         = "Recherche du produit avec la référence : {}";
    public static final String LOG_SAVE                = "Création d'un nouveau produit avec la référence : {}";
    public static final String LOG_SAVE_SUCCESS        = "Produit créé avec succès. Id : {}";
    public static final String LOG_UPDATE              = "Mise à jour du produit avec l'id : {}";
    public static final String LOG_UPDATE_SUCCESS      = "Produit mis à jour avec succès. Id : {}";
    public static final String LOG_DELETE              = "Suppression du produit avec l'id : {}";
    public static final String LOG_DELETE_SUCCESS      = "Produit supprimé avec succès. Id : {}";

    // ── Messages d'erreur ──────────────────────────────────────

    public static final String ERR_NOT_FOUND           = "Produit avec l'id %d introuvable";
    public static final String ERR_REF_NOT_FOUND       = "Produit avec la référence '%s' introuvable";
    public static final String ERR_REF_ALREADY_EXISTS  = "Un produit avec la référence '%s' existe déjà";
}
