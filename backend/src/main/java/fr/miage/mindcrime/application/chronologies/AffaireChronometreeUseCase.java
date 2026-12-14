package fr.miage.mindcrime.application.chronologies;

import fr.miage.mindcrime.application.enqueteur.PartieIntrouvableException;
import fr.miage.mindcrime.application.port.chronologies.AffaireChronometreePort;
import fr.miage.mindcrime.application.port.chronologies.EmploiDuTempsPort;
import fr.miage.mindcrime.moteur.chronologies.AffaireChronometree;

/**
 * D3-B, parcours autonome : consulter une affaire chronométrée et accuser le suspect dont l'emploi du
 * temps est impossible. La réponse indique seulement si l'accusation est juste, sans révéler la solution.
 */
public class AffaireChronometreeUseCase {

    private final AffaireChronometreePort affaires;
    private final EmploiDuTempsPort parties;

    public AffaireChronometreeUseCase(AffaireChronometreePort affaires, EmploiDuTempsPort parties) {
        this.affaires = affaires;
        this.parties = parties;
    }

    public AffaireChronometree consulter(String affaireId) {
        return affaires.trouver(affaireId).orElseThrow(() -> new AffaireIntrouvableException(affaireId));
    }

    public AccusationEnregistree accuser(String partieId, String affaireId, String suspectCode) {
        if (!parties.partieExiste(partieId)) {
            throw new PartieIntrouvableException(partieId);
        }
        AffaireChronometree affaire = consulter(affaireId);
        if (affaire.suspect(suspectCode).isEmpty()) {
            throw new IllegalArgumentException("Suspect inconnu dans l'affaire " + affaireId + " : " + suspectCode);
        }
        String menteur = affaires.menteur(affaireId)
                .orElseThrow(() -> new IllegalStateException("Affaire sans solution enregistree : " + affaireId));
        return affaires.enregistrerAccusation(partieId, affaireId, suspectCode, menteur.equals(suspectCode));
    }
}
