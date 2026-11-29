package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.Map;
import java.util.Objects;

/** Un suspect, son rôle et sa vérité : où il était réellement à chaque instant. */
public record SuspectInterroge(String id, String nom, boolean coupable, Map<Integer, String> verite) {
    public SuspectInterroge {
        Objects.requireNonNull(id, "id ne peut pas etre null");
        Objects.requireNonNull(nom, "nom ne peut pas etre null");
        verite = Map.copyOf(Objects.requireNonNull(verite, "verite ne peut pas etre null"));
    }

    public String lieuA(int instant) {
        String lieu = verite.get(instant);
        if (lieu == null) {
            throw new IllegalArgumentException("aucune verite pour l'instant " + instant);
        }
        return lieu;
    }
}
