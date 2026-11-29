package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.Objects;

/** Une preuve que le joueur peut découvrir : un fait avéré sur un suspect. */
public record Preuve(String id, String suspectId, String lieu, int instant, String description) {
    public Preuve {
        Objects.requireNonNull(id, "id ne peut pas etre null");
        Objects.requireNonNull(suspectId, "suspectId ne peut pas etre null");
        Objects.requireNonNull(lieu, "lieu ne peut pas etre null");
        Objects.requireNonNull(description, "description ne peut pas etre null");
    }

    public Fait enFait() {
        return new Fait(lieu, instant);
    }
}
