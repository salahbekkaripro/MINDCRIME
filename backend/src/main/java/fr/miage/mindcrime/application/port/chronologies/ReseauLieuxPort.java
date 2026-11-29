package fr.miage.mindcrime.application.port.chronologies;

import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;

import java.util.Optional;

/** Accès en lecture aux réseaux de lieux de D3. */
public interface ReseauLieuxPort {

    Optional<ReseauLieux> trouver(String reseauId);
}
