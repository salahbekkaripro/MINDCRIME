package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * D4-B (mode Alibi) : ce que le détective sait à un moment de l'interrogatoire,
 * c'est-à-dire les réponses déjà données par le joueur, dans l'ordre.
 */
public record EtatAlibi(List<Fait> reponses) {

    public EtatAlibi {
        reponses = List.copyOf(Objects.requireNonNull(reponses, "reponses ne peut pas etre null"));
    }

    public static EtatAlibi initial() {
        return new EtatAlibi(List.of());
    }

    /** Nouvel état après une réponse du joueur ; l'état courant n'est pas modifié. */
    public EtatAlibi apres(Fait reponse) {
        List<Fait> suite = new ArrayList<>(reponses);
        suite.add(Objects.requireNonNull(reponse, "reponse ne peut pas etre null"));
        return new EtatAlibi(suite);
    }

    public Set<Integer> instantsDemandes() {
        return reponses.stream().map(Fait::instant).collect(Collectors.toSet());
    }
}
