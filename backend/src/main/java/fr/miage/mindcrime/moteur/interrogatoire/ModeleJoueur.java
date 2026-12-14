package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.List;

/**
 * D4-B : comment le détective imagine les réponses du joueur (nœuds HASARD de l'expectimax).
 * <p>
 * Le joueur ne voit pas les preuves du détective. On suppose donc qu'il choisit au hasard,
 * avec la même probabilité, un lieu qui ne contredit pas ses propres réponses passées
 * (même règle de trajet que D4-A : trajet(P, P') ≤ |t − t'|).
 */
public class ModeleJoueur {

    /** Lieux que le joueur peut annoncer à cet instant ; chacun a la probabilité 1 / taille. */
    public List<String> reponsesPossibles(ScenarioInterrogatoire scenario, EtatAlibi etat, int instant) {
        return scenario.plan().lieux().stream()
                .filter(lieu -> SelecteurReponse.coherent(scenario.plan(), lieu, instant, etat.reponses()))
                .toList();
    }
}
