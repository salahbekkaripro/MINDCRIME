package fr.miage.mindcrime.application.deduction;

import fr.miage.mindcrime.moteur.deduction.EvaluateurHypothese;
import fr.miage.mindcrime.moteur.deduction.Evaluation;
import fr.miage.mindcrime.moteur.deduction.RaisonIncertitude;
import fr.miage.mindcrime.moteur.deduction.RequeteDeduction;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Adaptateur serveur vers D1/D4 et les vérifications D2/D3, sur une même révision. */
public interface SourcePartieDeduction {
    Optional<Contexte> charger(String partieId, Optional<String> joueurAuthentifie);

    /** La visibilité identifie précisément les droits et les données révélées du lecteur. */
    record Contexte(RequeteDeduction requete, String visibilite,
                    Optional<EvaluateurHypothese> logique, Optional<EvaluateurHypothese> temporel) {
        public Contexte {
            Objects.requireNonNull(requete);
            if (visibilite == null || visibilite.isBlank()) throw new IllegalArgumentException("Visibilité requise");
            Objects.requireNonNull(logique);
            Objects.requireNonNull(temporel);
        }

        List<EvaluateurHypothese> evaluateurs() {
            return List.of(
                    logique.orElse((h, r) -> Evaluation.indeterminee(RaisonIncertitude.VERIFICATION_LOGIQUE_INDISPONIBLE)),
                    temporel.orElse((h, r) -> Evaluation.indeterminee(RaisonIncertitude.VERIFICATION_TEMPORELLE_INDISPONIBLE)));
        }
    }
}
