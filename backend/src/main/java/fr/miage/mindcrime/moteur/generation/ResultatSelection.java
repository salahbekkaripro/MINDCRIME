package fr.miage.mindcrime.moteur.generation;

import fr.miage.mindcrime.moteur.modele.Indice;

import java.util.List;
import java.util.Objects;

public record ResultatSelection(
        boolean trouve,
        List<Indice> indices,
        int scoreDifficulte,
        int noeudsExplores,
        int branchesElaguees
) {
    public ResultatSelection {
        indices = List.copyOf(Objects.requireNonNull(indices, "indices ne peut pas etre null"));
        if (scoreDifficulte < 0) {
            throw new IllegalArgumentException("scoreDifficulte doit etre positif ou nul");
        }
        if (noeudsExplores < 0) {
            throw new IllegalArgumentException("noeudsExplores doit etre positif ou nul");
        }
        if (branchesElaguees < 0) {
            throw new IllegalArgumentException("branchesElaguees doit etre positif ou nul");
        }
    }
}