package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.modele.Lieu;

import java.util.List;

/**
 * Jeu de données de test identique au réseau « MANOIR » inséré par la migration D3.
 *
 * <pre>
 *   Bibliotheque(L2) --3-- Salon(L1) --4-- Cuisine(L3)
 *        |                   |                |
 *        2                   6                5
 *        |                   |                |
 *    Bureau(L5) ---10--- Jardin(L4) ---?--- Cave(L6)
 * </pre>
 * La liaison Jardin - Cave existe mais sa durée est inconnue.
 */
final class ReseauDemonstration {

    static final List<Lieu> LIEUX = List.of(
            new Lieu("L1", "Salon"),
            new Lieu("L2", "Bibliotheque"),
            new Lieu("L3", "Cuisine"),
            new Lieu("L4", "Jardin"),
            new Lieu("L5", "Bureau"),
            new Lieu("L6", "Cave")
    );

    static final List<Liaison> LIAISONS = List.of(
            new Liaison("L1", "L2", 3),
            new Liaison("L1", "L3", 4),
            new Liaison("L1", "L4", 6),
            new Liaison("L2", "L5", 2),
            new Liaison("L3", "L6", 5),
            new Liaison("L4", "L6", null),
            new Liaison("L5", "L4", 10)
    );

    private ReseauDemonstration() {
    }

    static ReseauLieux manoir() {
        return new ReseauLieux("MANOIR", "Manoir de demonstration", true, LIEUX, LIAISONS);
    }

    static ReseauLieux manoirIncomplet() {
        return new ReseauLieux("MANOIR-INCOMPLET", "Manoir incomplet", false, LIEUX, LIAISONS);
    }
}
