package fr.miage.mindcrime.application.port.chronologies;

import fr.miage.mindcrime.application.chronologies.EmploiDuTempsVerifie;
import fr.miage.mindcrime.moteur.chronologies.VerificationEmploiDuTemps;

import java.util.List;

/** Historique des vérifications d'emplois du temps (D3-B), rattaché à une Partie. */
public interface EmploiDuTempsPort {

    boolean partieExiste(String partieId);

    EmploiDuTempsVerifie enregistrer(String partieId, String reseauId, String suspect, VerificationEmploiDuTemps resultat);

    /** Vérifications de la partie, de la plus ancienne à la plus récente. */
    List<EmploiDuTempsVerifie> listerParPartie(String partieId);
}
