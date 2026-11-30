package fr.miage.mindcrime.moteur.deduction;

import java.util.List;
import java.util.Objects;

public record Evaluation(Statut statut, List<MotifElimination> motifs, List<RaisonIncertitude> raisons) {
    public enum Statut {
        COMPATIBLE, INCOMPATIBLE, INDETERMINE
    }

    public Evaluation {
        Objects.requireNonNull(statut, "statut");
        motifs = List.copyOf(motifs);
        raisons = List.copyOf(raisons);
        if ((statut == Statut.INDETERMINE) != !raisons.isEmpty())
            throw new IllegalArgumentException("Une raison est attendue uniquement pour une incertitude");
        if ((statut == Statut.INCOMPATIBLE) != !motifs.isEmpty()) {
            throw new IllegalArgumentException("Seule une incompatibilité possède des motifs, obligatoires");
        }
    }

    public Evaluation(Statut statut, List<MotifElimination> motifs) {
        this(statut, motifs, statut == Statut.INDETERMINE
                ? List.of(RaisonIncertitude.INFORMATIONS_INSUFFISANTES) : List.of());
    }

    public static Evaluation indeterminee(RaisonIncertitude raison) {
        return new Evaluation(Statut.INDETERMINE, List.of(), List.of(raison));
    }

    public static Evaluation compatible() {
        return new Evaluation(Statut.COMPATIBLE, List.of());
    }

    public static Evaluation indeterminee() {
        return new Evaluation(Statut.INDETERMINE, List.of());
    }

    public static Evaluation incompatible(MotifElimination motif) {
        return new Evaluation(Statut.INCOMPATIBLE, List.of(motif));
    }
}
