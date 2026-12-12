package fr.miage.mindcrime.application.chronologies;

public class AffaireIntrouvableException extends RuntimeException {

    public AffaireIntrouvableException(String affaireId) {
        super("Affaire chronometree introuvable : " + affaireId);
    }
}
