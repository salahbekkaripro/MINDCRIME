package fr.miage.mindcrime.moteur.chronologies;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Déplacement déclaré : le suspect affirme avoir quitté {@code lieuDepart} à {@code heureDepart} et
 * être arrivé à {@code lieuArrivee} à {@code heureArrivee}, le même jour (pas de passage de minuit en v0.1.0).
 */
public record DeplacementDeclare(
        String lieuDepart,
        LocalTime heureDepart,
        String lieuArrivee,
        LocalTime heureArrivee
) {

    public DeplacementDeclare {
        Objects.requireNonNull(lieuDepart, "lieuDepart ne peut pas etre null");
        Objects.requireNonNull(heureDepart, "heureDepart ne peut pas etre null");
        Objects.requireNonNull(lieuArrivee, "lieuArrivee ne peut pas etre null");
        Objects.requireNonNull(heureArrivee, "heureArrivee ne peut pas etre null");
        if (heureArrivee.isBefore(heureDepart)) {
            throw new IllegalArgumentException("L'heure d'arrivee (" + heureArrivee
                    + ") precede l'heure de depart (" + heureDepart + ")");
        }
    }

    /** Temps écoulé entre le départ et l'arrivée, en minutes entières. */
    public int tempsDisponibleMinutes() {
        return (int) Duration.between(heureDepart, heureArrivee).toMinutes();
    }
}
