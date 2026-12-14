package fr.miage.mindcrime.moteur.chronologies;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Étape d'un emploi du temps déclaré : le suspect affirme être arrivé à {@code lieuId} entre
 * {@code arriveeAuPlusTot} et {@code arriveeAuPlusTard}, puis y être resté {@code dureeSurPlaceMinutes}.
 * S'il arrive avant l'ouverture de la fenêtre, il attend sur place.
 */
public record EtapeEmploiDuTemps(
        String lieuId,
        LocalTime arriveeAuPlusTot,
        LocalTime arriveeAuPlusTard,
        int dureeSurPlaceMinutes
) {

    public EtapeEmploiDuTemps {
        Objects.requireNonNull(lieuId, "lieuId ne peut pas etre null");
        Objects.requireNonNull(arriveeAuPlusTot, "arriveeAuPlusTot ne peut pas etre null");
        Objects.requireNonNull(arriveeAuPlusTard, "arriveeAuPlusTard ne peut pas etre null");
        if (arriveeAuPlusTard.isBefore(arriveeAuPlusTot)) {
            throw new IllegalArgumentException("Fenetre d'arrivee inversee au lieu " + lieuId + " : "
                    + arriveeAuPlusTot + " apres " + arriveeAuPlusTard);
        }
        if (dureeSurPlaceMinutes < 0) {
            throw new IllegalArgumentException("La duree sur place ne peut pas etre negative : " + dureeSurPlaceMinutes);
        }
    }

    int ouvertureMinutes() {
        return arriveeAuPlusTot.getHour() * 60 + arriveeAuPlusTot.getMinute();
    }

    int fermetureMinutes() {
        return arriveeAuPlusTard.getHour() * 60 + arriveeAuPlusTard.getMinute();
    }
}
