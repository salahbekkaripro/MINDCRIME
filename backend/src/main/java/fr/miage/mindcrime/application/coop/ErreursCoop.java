package fr.miage.mindcrime.application.coop;

/** Erreurs métier de la partie coopérative, traduites en codes HTTP par l'API. */
public final class ErreursCoop {

    private ErreursCoop() {
    }

    /** Partie, joueur ou affaire inconnus : 404. */
    public static class Introuvable extends RuntimeException {
        public Introuvable(String message) {
            super(message);
        }
    }

    /** Action impossible dans l'état actuel de la partie : 409. */
    public static class EtatInvalide extends RuntimeException {
        public EtatInvalide(String message) {
            super(message);
        }
    }
}
