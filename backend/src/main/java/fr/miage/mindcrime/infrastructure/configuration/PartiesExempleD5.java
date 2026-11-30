package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.deduction.SourcePartieDeduction;
import fr.miage.mindcrime.moteur.deduction.*;
import java.util.*;



/** Jeux publics avec réponses préparées, activés uniquement pour essayer D5 en local. */
class PartiesExempleD5 implements SourcePartieDeduction {
    public Optional<Contexte> charger(String id, Optional<String> joueur) {
        if (!Set.of("exemple", "sans-horaire", "sans-d3").contains(id)) return Optional.empty();
        return Optional.of(exemple(id, 1, "exemple-public", !id.equals("sans-horaire"), !id.equals("sans-d3")));
    }

    static Contexte exemple(String id, long revision, String vue, boolean horaireVisible, boolean avecD3) {
        var entree = new RequeteDeduction(id, revision,
                List.of(new VariableHypothese("suspect", List.of("Alice", "Bruno"))),
                "suspect", horaireVisible ? Set.of("I-02") : Set.of(), 100);
        EvaluateurHypothese logique = (h, r) -> Evaluation.compatible();
        EvaluateurHypothese trajet = (h, r) -> {
            if (!h.valeur("suspect").orElse("").equals("Bruno")) return Evaluation.compatible();
            if (!r.indicesAccessibles().contains("I-02"))
                return Evaluation.indeterminee(RaisonIncertitude.HORAIRE_INCONNU);
            return Evaluation.incompatible(new MotifElimination("trajet", List.of("I-02"),
                    "Le trajet de Bruno demande huit minutes. Il en avait cinq."));
        };
        return new Contexte(entree, vue, Optional.of(logique), avecD3 ? Optional.of(trajet) : Optional.empty());
    }
}
