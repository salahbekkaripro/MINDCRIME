package fr.miage.mindcrime.moteur.contraintes;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Décision sur le sous-ensemble exploitable ; complétude sur l'instantané préparé. */
public record ResultatCoherence(DecisionCoherence decision, CompletudeAnalyse completude,
                                List<DeclarationNonExploitable> nonExploitables,
                                int contraintesAppliquees, Optional<CauseArret> causeArret) {
    public enum CauseArret { BUDGET_EPUISE, ANNULATION }

    public ResultatCoherence {
        Objects.requireNonNull(decision, "decision");
        Objects.requireNonNull(completude, "completude");
        nonExploitables = List.copyOf(nonExploitables);
        causeArret = Objects.requireNonNull(causeArret, "causeArret");
        if (contraintesAppliquees < 0 || (decision == DecisionCoherence.INDETERMINE) != causeArret.isPresent()
                || (completude == CompletudeAnalyse.COMPLETE) != nonExploitables.isEmpty()) {
            throw new ErreurContratAnalyse("Décision, complétude ou motif d'arrêt incohérent.");
        }
    }
}
