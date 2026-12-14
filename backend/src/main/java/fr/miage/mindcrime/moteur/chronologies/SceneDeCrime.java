package fr.miage.mindcrime.moteur.chronologies;

import java.time.LocalTime;
import java.util.Objects;

/** Lieu et heure du crime, tels que l'enquête les établit. */
public record SceneDeCrime(String lieuId, LocalTime heure) {

    public SceneDeCrime {
        Objects.requireNonNull(lieuId, "lieuId ne peut pas etre null");
        Objects.requireNonNull(heure, "heure ne peut pas etre null");
    }

    /** Étape « présent sur la scène du crime à l'heure exacte », sans durée sur place. */
    EtapeEmploiDuTemps commeEtape() {
        return new EtapeEmploiDuTemps(lieuId, heure, heure, 0);
    }
}
