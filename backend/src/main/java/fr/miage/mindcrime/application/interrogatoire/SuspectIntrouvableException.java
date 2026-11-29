package fr.miage.mindcrime.application.interrogatoire;

public class SuspectIntrouvableException extends RuntimeException {
    public SuspectIntrouvableException(String suspectId) {
        super("Suspect introuvable : " + suspectId);
    }
}
