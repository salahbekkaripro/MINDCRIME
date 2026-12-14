package fr.miage.mindcrime.moteur.interrogatoire;

/**
 * D4-B : la question que le détective pose ensuite (« Où étiez-vous à {instant} ? »)
 * et la probabilité de démasquer le joueur, calculée par l'expectimax.
 */
public record ConseilDetective(int instant, double probabiliteDemasquer) {
}
