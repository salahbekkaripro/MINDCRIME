package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.Objects;

/**
 * « Le suspect était dans tel lieu à tel instant » : une déclaration du suspect
 * ou une preuve révélée au joueur. L'instant est en minutes depuis minuit (21 h 00 = 1260).
 */
public record Fait(String lieu, int instant) {
    public Fait {
        Objects.requireNonNull(lieu, "lieu ne peut pas etre null");
    }
}
