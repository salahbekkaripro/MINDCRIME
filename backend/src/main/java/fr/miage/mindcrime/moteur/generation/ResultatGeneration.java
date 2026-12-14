package fr.miage.mindcrime.moteur.generation;

import fr.miage.mindcrime.moteur.modele.Enquete;
import fr.miage.mindcrime.moteur.modele.StatutUnicite;

import java.util.Objects;
import java.util.Optional;

public record ResultatGeneration(
        StatutUnicite statut,
        Enquete enquete,
        int noeudsExplores,
        int noeudsSelectionExplores,
        int branchesSelectionElaguees,
        int scoreDifficulte
) {
    public ResultatGeneration {
        Objects.requireNonNull(statut, "statut ne peut pas etre null");
        if (noeudsExplores < 0) {
            throw new IllegalArgumentException("noeudsExplores doit etre positif ou nul");
        }
        if (noeudsSelectionExplores < 0) {
            throw new IllegalArgumentException("noeudsSelectionExplores doit etre positif ou nul");
        }
        if (branchesSelectionElaguees < 0) {
            throw new IllegalArgumentException("branchesSelectionElaguees doit etre positif ou nul");
        }
        if (scoreDifficulte < 0) {
            throw new IllegalArgumentException("scoreDifficulte doit etre positif ou nul");
        }
    }

    public ResultatGeneration(StatutUnicite statut, Enquete enquete, int noeudsExplores) {
        this(statut, enquete, noeudsExplores, 0, 0, 0);
    }

    public Optional<Enquete> enqueteOpt() {
        return Optional.ofNullable(enquete);
    }
}