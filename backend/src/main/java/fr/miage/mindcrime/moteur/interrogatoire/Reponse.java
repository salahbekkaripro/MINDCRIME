package fr.miage.mindcrime.moteur.interrogatoire;

/**
 * Réponse d'un suspect. Un lieu {@code null} signifie « Je ne m'en souviens pas ».
 * {@code mensonge} n'est jamais montré au joueur : il sert aux tests et à la persistance.
 */
public record Reponse(String lieu, boolean mensonge) {

    public static Reponse oubli() {
        return new Reponse(null, false);
    }

    public boolean estOubli() {
        return lieu == null;
    }
}
