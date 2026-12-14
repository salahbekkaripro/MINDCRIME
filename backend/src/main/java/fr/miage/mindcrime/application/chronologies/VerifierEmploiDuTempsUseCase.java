package fr.miage.mindcrime.application.chronologies;

import fr.miage.mindcrime.application.enqueteur.PartieIntrouvableException;
import fr.miage.mindcrime.application.port.chronologies.EmploiDuTempsPort;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.moteur.chronologies.EmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import fr.miage.mindcrime.moteur.chronologies.VerificateurEmploiDuTemps;
import fr.miage.mindcrime.moteur.chronologies.VerificationEmploiDuTemps;

import java.util.List;

/** D3-B : vérifier un emploi du temps complet dans une partie et l'enregistrer. */
public class VerifierEmploiDuTempsUseCase {

    private final ReseauLieuxPort reseaux;
    private final EmploiDuTempsPort emplois;
    private final VerificateurEmploiDuTemps verificateur;

    public VerifierEmploiDuTempsUseCase(ReseauLieuxPort reseaux, EmploiDuTempsPort emplois,
                                        VerificateurEmploiDuTemps verificateur) {
        this.reseaux = reseaux;
        this.emplois = emplois;
        this.verificateur = verificateur;
    }

    public EmploiDuTempsVerifie executer(String partieId, String reseauId, String suspect, EmploiDuTemps emploiDuTemps) {
        verifierPartie(partieId);
        ReseauLieux reseau = reseaux.trouver(reseauId).orElseThrow(() -> new ReseauIntrouvableException(reseauId));
        VerificationEmploiDuTemps resultat = verificateur.verifier(reseau, emploiDuTemps);
        return emplois.enregistrer(partieId, reseauId, suspect, resultat);
    }

    public List<EmploiDuTempsVerifie> historique(String partieId) {
        verifierPartie(partieId);
        return emplois.listerParPartie(partieId);
    }

    private void verifierPartie(String partieId) {
        if (!emplois.partieExiste(partieId)) {
            throw new PartieIntrouvableException(partieId);
        }
    }
}
