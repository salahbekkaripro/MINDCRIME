package fr.miage.mindcrime.moteur.chronologies;

import java.util.List;
import java.util.Objects;

/**
 * Chemin dans un réseau de lieux.
 *
 * @param etapes                identifiants des lieux traversés, départ et arrivée inclus
 * @param dureeMinutes          somme des durées des liaisons parcourues (les durées inconnues comptent 0)
 * @param contientDureeInconnue vrai si au moins une liaison du chemin a une durée inconnue ; la durée
 *                              n'est alors qu'une borne inférieure
 */
public record Trajet(List<String> etapes, int dureeMinutes, boolean contientDureeInconnue) {

    public Trajet {
        Objects.requireNonNull(etapes, "etapes ne peut pas etre null");
        if (etapes.isEmpty()) {
            throw new IllegalArgumentException("Un trajet contient au moins son lieu de depart");
        }
        if (dureeMinutes < 0) {
            throw new IllegalArgumentException("La duree d'un trajet ne peut pas etre negative");
        }
        etapes = List.copyOf(etapes);
    }

    public String depart() {
        return etapes.getFirst();
    }

    public String arrivee() {
        return etapes.getLast();
    }
}
