package fr.miage.mindcrime.moteur.chronologies;

import java.util.Objects;

/**
 * Liaison directe et non orientée entre deux lieux d'un réseau.
 *
 * <p>Une durée {@code null} signifie que la liaison existe mais que sa durée n'a pas été mesurée :
 * elle ne permet ni de prouver qu'un trajet est possible, ni qu'il est impossible.</p>
 *
 * @param lieuA        identifiant d'une extrémité
 * @param lieuB        identifiant de l'autre extrémité
 * @param dureeMinutes durée minimale de parcours en minutes, positive ou nulle, ou {@code null} si inconnue
 */
public record Liaison(String lieuA, String lieuB, Integer dureeMinutes) {

    public Liaison {
        Objects.requireNonNull(lieuA, "lieuA ne peut pas etre null");
        Objects.requireNonNull(lieuB, "lieuB ne peut pas etre null");
        if (lieuA.equals(lieuB)) {
            throw new IllegalArgumentException("Une liaison doit relier deux lieux distincts : " + lieuA);
        }
        if (dureeMinutes != null && dureeMinutes < 0) {
            throw new IllegalArgumentException("La duree d'une liaison ne peut pas etre negative : " + dureeMinutes);
        }
    }

    public boolean dureeConnue() {
        return dureeMinutes != null;
    }

    public boolean relie(String lieuId) {
        return lieuA.equals(lieuId) || lieuB.equals(lieuId);
    }

    /** Renvoie l'extrémité opposée à {@code lieuId}, qui doit être une extrémité de cette liaison. */
    public String autreExtremite(String lieuId) {
        if (lieuA.equals(lieuId)) {
            return lieuB;
        }
        if (lieuB.equals(lieuId)) {
            return lieuA;
        }
        throw new IllegalArgumentException("Le lieu " + lieuId + " n'est pas une extremite de cette liaison");
    }
}
