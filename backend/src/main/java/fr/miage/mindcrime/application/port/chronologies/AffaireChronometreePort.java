package fr.miage.mindcrime.application.port.chronologies;

import fr.miage.mindcrime.application.chronologies.AccusationEnregistree;
import fr.miage.mindcrime.moteur.chronologies.AffaireChronometree;

import java.util.Optional;

/** Affaires chronométrées de D3-B. Le menteur n'est lu que pour contrôler une accusation. */
public interface AffaireChronometreePort {

    Optional<AffaireChronometree> trouver(String affaireId);

    /** Code du suspect dont l'emploi du temps est impossible ; information privée. */
    Optional<String> menteur(String affaireId);

    AccusationEnregistree enregistrerAccusation(String partieId, String affaireId, String suspectCode, boolean correct);
}
