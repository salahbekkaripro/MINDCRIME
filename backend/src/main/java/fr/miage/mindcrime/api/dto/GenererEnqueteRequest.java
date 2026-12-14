package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.moteur.modele.NiveauDifficulte;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record GenererEnqueteRequest(
        Long seed,
        @Min(value = 3, message = "nombreSuspects doit etre au moins 3")
        @Max(value = 6, message = "nombreSuspects doit etre au plus 6")
        Integer nombreSuspects,
        NiveauDifficulte difficulte,
        @Min(value = 1, message = "budgetIndicesMax doit etre au moins 1")
        @Max(value = 24, message = "budgetIndicesMax doit etre au plus 24")
        Integer budgetIndicesMax
) {
    public GenererEnqueteRequest(Long seed, Integer nombreSuspects) {
        this(seed, nombreSuspects, null, null);
    }

    public long seedOuDefaut() {
        return seed != null ? seed : System.currentTimeMillis();
    }

    public int nombreSuspectsOuDefaut() {
        return nombreSuspects != null ? nombreSuspects : 5;
    }

    public NiveauDifficulte difficulteOuDefaut() {
        return difficulte != null ? difficulte : NiveauDifficulte.MOYEN;
    }

    public int budgetIndicesMaxOuDefaut() {
        int n = nombreSuspectsOuDefaut();
        NiveauDifficulte d = difficulteOuDefaut();
        return budgetIndicesMax != null ? budgetIndicesMax : d.budgetIndicesParDefaut(n);
    }
}