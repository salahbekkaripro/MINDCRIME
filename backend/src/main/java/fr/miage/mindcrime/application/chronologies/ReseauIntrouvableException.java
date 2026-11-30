package fr.miage.mindcrime.application.chronologies;

public class ReseauIntrouvableException extends RuntimeException {

    public ReseauIntrouvableException(String reseauId) {
        super("Reseau de lieux introuvable : " + reseauId);
    }
}
