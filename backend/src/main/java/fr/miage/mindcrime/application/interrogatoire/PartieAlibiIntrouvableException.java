package fr.miage.mindcrime.application.interrogatoire;

public class PartieAlibiIntrouvableException extends RuntimeException {
    public PartieAlibiIntrouvableException(String id) {
        super("Partie Alibi introuvable : " + id);
    }
}
