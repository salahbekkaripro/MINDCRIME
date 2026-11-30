package fr.miage.mindcrime.moteur.chronologies;

/**
 * Résultat de la vérification spatio-temporelle d'un déplacement.
 *
 * <p>Aucun statut ne désigne un coupable : « compatible » signifie seulement que les contraintes connues
 * n'excluent pas le déplacement, pas que la déclaration est vraie.</p>
 */
public enum StatutDeplacement {
    /** Un trajet de durée entièrement connue tient dans le temps disponible. */
    COMPATIBLE,
    /** Dans un réseau complet, même la borne inférieure de durée dépasse le temps disponible, ou aucun chemin n'existe. */
    INCOMPATIBLE,
    /** Les informations (durées inconnues, réseau incomplet) ne permettent pas de conclure. */
    NON_VERIFIABLE
}
