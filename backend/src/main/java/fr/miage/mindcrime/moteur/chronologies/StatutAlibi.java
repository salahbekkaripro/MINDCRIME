package fr.miage.mindcrime.moteur.chronologies;

/** Verdict du test d'alibi par insertion. Aucun statut ne désigne un coupable. */
public enum StatutAlibi {
    /** Aucune façon de passer sur la scène du crime n'est compatible avec l'emploi du temps déclaré. */
    SOLIDE,
    /** Un passage sur la scène du crime est compatible, ou l'emploi du temps déclaré est lui-même impossible. */
    COUPABLE_POSSIBLE,
    /** Aucun passage n'est prouvé possible, mais une information manquante empêche de l'exclure. */
    NON_VERIFIABLE
}
