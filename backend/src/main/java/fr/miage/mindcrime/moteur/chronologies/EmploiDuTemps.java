package fr.miage.mindcrime.moteur.chronologies;

import java.util.List;
import java.util.Objects;

/** Suite ordonnée d'étapes déclarées par un suspect, le même jour. */
public record EmploiDuTemps(List<EtapeEmploiDuTemps> etapes) {

    public static final int ETAPES_MAX = 20;

    public EmploiDuTemps {
        Objects.requireNonNull(etapes, "etapes ne peut pas etre null");
        if (etapes.isEmpty()) {
            throw new IllegalArgumentException("Un emploi du temps contient au moins une etape");
        }
        if (etapes.size() > ETAPES_MAX) {
            throw new IllegalArgumentException("Un emploi du temps contient au plus " + ETAPES_MAX + " etapes");
        }
        etapes = List.copyOf(etapes);
    }
}
