package fr.miage.mindcrime.moteur.generation;

import fr.miage.mindcrime.moteur.modele.NiveauDifficulte;

import java.util.Objects;

public record ParametresGeneration(
        String partieId,
        long seed,
        int nombreSuspects,
        int budgetNoeudsMax,
        NiveauDifficulte difficulte,
        int budgetIndicesMax
) {
    public static final int NOMBRE_SUSPECTS_MIN = 3;
    public static final int NOMBRE_SUSPECTS_MAX = 6;
    public static final int BUDGET_DEFAUT = 5000;

    public ParametresGeneration {
        Objects.requireNonNull(partieId, "partieId ne peut pas etre null");
        Objects.requireNonNull(difficulte, "difficulte ne peut pas etre null");
        if (partieId.isBlank()) {
            throw new IllegalArgumentException("partieId ne peut pas etre vide");
        }
        if (nombreSuspects < NOMBRE_SUSPECTS_MIN || nombreSuspects > NOMBRE_SUSPECTS_MAX) {
            throw new IllegalArgumentException("nombreSuspects doit etre entre 3 et 6");
        }
        if (budgetNoeudsMax <= 0) {
            throw new IllegalArgumentException("budgetNoeudsMax doit etre strictement positif");
        }
        if (budgetIndicesMax <= 0) {
            throw new IllegalArgumentException("budgetIndicesMax doit etre strictement positif");
        }
    }

    public ParametresGeneration(String partieId, long seed, int nombreSuspects) {
        this(
                partieId,
                seed,
                nombreSuspects,
                BUDGET_DEFAUT,
                NiveauDifficulte.MOYEN,
                NiveauDifficulte.MOYEN.budgetIndicesParDefaut(nombreSuspects)
        );
    }

    public ParametresGeneration(String partieId, long seed, int nombreSuspects, int budgetNoeudsMax) {
        this(
                partieId,
                seed,
                nombreSuspects,
                budgetNoeudsMax,
                NiveauDifficulte.MOYEN,
                NiveauDifficulte.MOYEN.budgetIndicesParDefaut(nombreSuspects)
        );
    }

    public ParametresGeneration(String partieId, long seed, int nombreSuspects, NiveauDifficulte difficulte) {
        this(
                partieId,
                seed,
                nombreSuspects,
                BUDGET_DEFAUT,
                Objects.requireNonNull(difficulte, "difficulte ne peut pas etre null"),
                difficulte.budgetIndicesParDefaut(nombreSuspects)
        );
    }

    public ParametresGeneration(
            String partieId,
            long seed,
            int nombreSuspects,
            NiveauDifficulte difficulte,
            int budgetIndicesMax
    ) {
        this(partieId, seed, nombreSuspects, BUDGET_DEFAUT, difficulte, budgetIndicesMax);
    }
}