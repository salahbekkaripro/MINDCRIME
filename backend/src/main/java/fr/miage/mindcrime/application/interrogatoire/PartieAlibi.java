package fr.miage.mindcrime.application.interrogatoire;

import fr.miage.mindcrime.moteur.interrogatoire.Fait;

import java.util.List;
import java.util.Objects;

/**
 * D4-B : une partie en mode Alibi. Le joueur incarne le suspect {@code suspectId} ;
 * {@code questionCourante} est l'instant demandé par le détective (null si la partie est finie)
 * et {@code probabiliteDemasquer} la valeur que l'expectimax a donnée à cette question.
 */
public record PartieAlibi(
        String id,
        String suspectId,
        List<Fait> reponses,
        int questionsRestantes,
        Integer questionCourante,
        double probabiliteDemasquer,
        StatutAlibi statut,
        String verdict
) {
    public PartieAlibi {
        Objects.requireNonNull(id, "id ne peut pas etre null");
        Objects.requireNonNull(suspectId, "suspectId ne peut pas etre null");
        Objects.requireNonNull(statut, "statut ne peut pas etre null");
        reponses = List.copyOf(Objects.requireNonNull(reponses, "reponses ne peut pas etre null"));
    }
}
