package fr.miage.mindcrime.application.interrogatoire;

public class PartieAlibiTermineeException extends RuntimeException {
    public PartieAlibiTermineeException(String id) {
        super("La partie Alibi " + id + " est terminee : le detective ne pose plus de question.");
    }
}
