package fr.miage.mindcrime.moteur.modele;

public enum NiveauDifficulte {
    FACILE,
    MOYEN,
    DIFFICILE;

    public int budgetIndicesParDefaut(int nombreSuspects) {
        return switch (this) {
            case FACILE, MOYEN -> nombreSuspects;
            case DIFFICILE -> nombreSuspects - 1;
        };
    }

    public int scoreCible(int nombreInnocents) {
        return switch (this) {
            case FACILE -> nombreInnocents;
            case MOYEN -> 2 * nombreInnocents;
            case DIFFICILE -> 4 * nombreInnocents;
        };
    }
}