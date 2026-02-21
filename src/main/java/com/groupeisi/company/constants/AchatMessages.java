package com.groupeisi.company.constants;

/**
 * Constantes de messages liés au domaine Achat.
 * Tous les messages affichés dans les services, logs et exceptions
 * doivent être définis ici — aucun texte en dur dans le code métier.
 */
public final class AchatMessages {

    private AchatMessages() {
        // Classe utilitaire — instanciation interdite
    }

    // ── Messages de log ────────────────────────────────────────

    public static final String LOG_FIND_ALL            = "Récupération de tous les achats";
    public static final String LOG_FIND_ALL_RESULT     = "{} achat(s) trouvé(s)";
    public static final String LOG_FIND_BY_ID          = "Recherche de l'achat avec l'id : {}";
    public static final String LOG_FIND_BY_PRODUIT     = "Récupération des achats pour le produit id : {}";
    public static final String LOG_SAVE                = "Enregistrement d'un achat pour le produit id : {}";
    public static final String LOG_SAVE_SUCCESS        = "Achat enregistré. Id : {}. Nouveau stock de '{}' : {}";
    public static final String LOG_DELETE              = "Suppression de l'achat avec l'id : {}";
    public static final String LOG_DELETE_SUCCESS      = "Achat supprimé avec succès. Id : {}";

    // ── Messages d'erreur ──────────────────────────────────────

    public static final String ERR_NOT_FOUND           = "Achat avec l'id %d introuvable";
    public static final String ERR_PRODUIT_NOT_FOUND   = "Impossible d'enregistrer l'achat : produit avec l'id %d introuvable";
}
