package fr.miage.mindcrime.application.port.chronologies;

import fr.miage.mindcrime.application.chronologies.VerificationEnregistree;
import fr.miage.mindcrime.moteur.chronologies.DeplacementDeclare;
import fr.miage.mindcrime.moteur.chronologies.VerificationDeplacement;

import java.util.List;

/** Historique des vérifications de déplacements, rattaché à une Partie. */
public interface VerificationDeplacementPort {

    boolean partieExiste(String partieId);

    VerificationEnregistree enregistrer(
            String partieId,
            String reseauId,
            String suspect,
            DeplacementDeclare deplacement,
            VerificationDeplacement resultat
    );

    /** Vérifications de la partie, de la plus ancienne à la plus récente. */
    List<VerificationEnregistree> listerParPartie(String partieId);
}
