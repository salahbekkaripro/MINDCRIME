package fr.miage.mindcrime.application.chronologies;

import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;

public class ConsulterReseauUseCase {

    private final ReseauLieuxPort reseaux;

    public ConsulterReseauUseCase(ReseauLieuxPort reseaux) {
        this.reseaux = reseaux;
    }

    public ReseauLieux executer(String reseauId) {
        return reseaux.trouver(reseauId).orElseThrow(() -> new ReseauIntrouvableException(reseauId));
    }
}
