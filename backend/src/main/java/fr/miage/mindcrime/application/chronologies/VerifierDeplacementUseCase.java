package fr.miage.mindcrime.application.chronologies;

import fr.miage.mindcrime.application.enqueteur.PartieIntrouvableException;
import fr.miage.mindcrime.application.port.chronologies.ReseauLieuxPort;
import fr.miage.mindcrime.application.port.chronologies.VerificationDeplacementPort;
import fr.miage.mindcrime.moteur.chronologies.DeplacementDeclare;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import fr.miage.mindcrime.moteur.chronologies.VerificateurDeplacement;
import fr.miage.mindcrime.moteur.chronologies.VerificationDeplacement;

import java.util.List;

/**
 * Parcours S3 (Alibi / D3-A) : vérifier un déplacement déclaré dans une partie et l'enregistrer.
 * Ce cas d'utilisation ne dépend d'aucun résultat de D1, D2, D4 ou D5.
 */
public class VerifierDeplacementUseCase {

    private final ReseauLieuxPort reseaux;
    private final VerificationDeplacementPort verifications;
    private final VerificateurDeplacement verificateur;

    public VerifierDeplacementUseCase(
            ReseauLieuxPort reseaux,
            VerificationDeplacementPort verifications,
            VerificateurDeplacement verificateur
    ) {
        this.reseaux = reseaux;
        this.verifications = verifications;
        this.verificateur = verificateur;
    }

    public VerificationEnregistree executer(
            String partieId,
            String reseauId,
            String suspect,
            DeplacementDeclare deplacement
    ) {
        if (!verifications.partieExiste(partieId)) {
            throw new PartieIntrouvableException(partieId);
        }
        ReseauLieux reseau = reseaux.trouver(reseauId).orElseThrow(() -> new ReseauIntrouvableException(reseauId));
        VerificationDeplacement resultat = verificateur.verifier(reseau, deplacement);
        return verifications.enregistrer(partieId, reseauId, suspect, deplacement, resultat);
    }

    public List<VerificationEnregistree> historique(String partieId) {
        if (!verifications.partieExiste(partieId)) {
            throw new PartieIntrouvableException(partieId);
        }
        return verifications.listerParPartie(partieId);
    }
}
