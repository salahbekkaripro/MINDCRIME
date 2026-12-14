package fr.miage.mindcrime.moteur.chronologies;

import java.util.List;
import java.util.Objects;

/**
 * Résultat global d'un emploi du temps.
 *
 * @param statut            INCOMPATIBLE si une étape l'est, COMPATIBLE si toutes le sont, sinon NON_VERIFIABLE
 * @param etapes            étapes évaluées, dans l'ordre ; l'évaluation s'arrête à la première étape incompatible
 * @param etapeDecisive     ordre de la première étape incompatible, ou de la première non vérifiable ;
 *                          {@code null} si tout est compatible
 * @param etapesNonEvaluees nombre d'étapes situées après la première étape incompatible
 * @param motif             explication globale
 */
public record VerificationEmploiDuTemps(
        StatutDeplacement statut,
        List<VerificationEtape> etapes,
        Integer etapeDecisive,
        int etapesNonEvaluees,
        String motif
) {

    public VerificationEmploiDuTemps {
        Objects.requireNonNull(statut, "statut ne peut pas etre null");
        Objects.requireNonNull(motif, "motif ne peut pas etre null");
        etapes = List.copyOf(etapes);
    }
}
