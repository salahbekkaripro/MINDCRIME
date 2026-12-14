package fr.miage.mindcrime.moteur.chronologies;

import java.util.Objects;

/**
 * Résultat du test d'alibi d'un suspect.
 *
 * @param statut           verdict
 * @param positionPassage  si un passage est possible, nombre d'étapes déclarées avant le passage sur la scène
 *                         (0 = avant la première étape) ; {@code null} sinon
 * @param motif            explication lisible
 */
public record ResultatAlibi(StatutAlibi statut, Integer positionPassage, String motif) {

    public ResultatAlibi {
        Objects.requireNonNull(statut, "statut ne peut pas etre null");
        Objects.requireNonNull(motif, "motif ne peut pas etre null");
    }
}
