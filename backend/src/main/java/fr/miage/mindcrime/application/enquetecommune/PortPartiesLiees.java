package fr.miage.mindcrime.application.enquetecommune;

import java.util.*;
import java.util.function.Supplier;

public interface PortPartiesLiees {
    <T> T creation(Supplier<T> operation);
    <T> T transaction(UUID partie, Supplier<T> operation);
    void initialiser(PartieLiee partie, UUID lecteur, String nomLecteur);
    Optional<PartieLiee> charger(UUID partie, UUID lecteur);
    default Optional<PartieLiee> chargerPrive(UUID partie, UUID lecteur) { return charger(partie,lecteur); }
    List<Memoire> reponses(UUID partie);
    void memoriser(UUID partie, Memoire reponse);
    record Memoire(String suspectId, int instant, String lieuId, boolean mensonge, UUID declarationId) { }
}
