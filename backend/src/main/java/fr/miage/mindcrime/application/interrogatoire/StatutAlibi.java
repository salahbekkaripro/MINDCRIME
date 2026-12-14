package fr.miage.mindcrime.application.interrogatoire;

/** D4-B : état d'une partie en mode Alibi. */
public enum StatutAlibi {
    /** Le détective attend la réponse à sa question courante. */
    EN_COURS,
    /** Une réponse a contredit une preuve, une réponse passée, ou était un aveu. */
    DEMASQUE,
    /** Le joueur a tenu toutes les questions sans se contredire. */
    RELACHE
}
