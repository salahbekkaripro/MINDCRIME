package fr.miage.mindcrime.application.interrogatoire;

import java.util.Objects;

/** Une réponse donnée par un suspect pendant une partie. {@code lieu} vaut null pour « Je ne m'en souviens pas ». */
public record DeclarationEnregistree(String suspectId, int instant, String lieu, boolean mensonge) {
    public DeclarationEnregistree {
        Objects.requireNonNull(suspectId, "suspectId ne peut pas etre null");
    }
}
