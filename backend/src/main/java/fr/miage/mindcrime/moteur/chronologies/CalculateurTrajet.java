package fr.miage.mindcrime.moteur.chronologies;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Plus court chemin entre deux lieux par l'algorithme de Dijkstra.
 *
 * <p>Implémentation : liste d'adjacence ({@link ReseauLieux#liaisonsDepuis}) et file de priorité
 * binaire avec suppression paresseuse (une entrée périmée est ignorée lorsqu'elle sort de la file).
 * Complexité O((V + E) log V) en temps et O(V + E) en mémoire. Dijkstra est correct car toutes les
 * durées sont positives ou nulles.</p>
 *
 * <p>À distance égale, le lieu d'identifiant le plus petit est traité en premier, et un prédécesseur
 * n'est remplacé que par un chemin strictement plus court : le trajet renvoyé est donc reproductible.</p>
 */
public class CalculateurTrajet {

    /** Traitement des liaisons dont la durée est inconnue. */
    public enum PolitiqueDureeInconnue {
        /** Les liaisons sans durée sont ignorées : le résultat est un trajet dont la durée est prouvée. */
        IGNORER,
        /** Les liaisons sans durée comptent 0 minute : le résultat est une borne inférieure optimiste. */
        COMPTER_ZERO
    }

    private record Entree(String lieuId, int distance) {
    }

    private static final Comparator<Entree> ORDRE = Comparator
            .comparingInt(Entree::distance)
            .thenComparing(Entree::lieuId);

    public Optional<Trajet> plusCourt(
            ReseauLieux reseau,
            String depart,
            String arrivee,
            PolitiqueDureeInconnue politique
    ) {
        if (!reseau.contient(depart)) {
            throw new LieuInconnuException(reseau.id(), depart);
        }
        if (!reseau.contient(arrivee)) {
            throw new LieuInconnuException(reseau.id(), arrivee);
        }

        Map<String, Integer> distance = new HashMap<>();
        Map<String, String> predecesseur = new HashMap<>();
        Map<String, Boolean> inconnueSurChemin = new HashMap<>();
        Set<String> fixes = new HashSet<>();
        PriorityQueue<Entree> file = new PriorityQueue<>(ORDRE);

        distance.put(depart, 0);
        inconnueSurChemin.put(depart, false);
        file.add(new Entree(depart, 0));

        while (!file.isEmpty()) {
            Entree courante = file.poll();
            String lieu = courante.lieuId();
            if (!fixes.add(lieu)) {
                continue; // entrée périmée : ce lieu a déjà sa distance définitive
            }
            if (lieu.equals(arrivee)) {
                break;
            }
            for (Liaison liaison : reseau.liaisonsDepuis(lieu)) {
                if (!liaison.dureeConnue() && politique == PolitiqueDureeInconnue.IGNORER) {
                    continue;
                }
                String voisin = liaison.autreExtremite(lieu);
                if (fixes.contains(voisin)) {
                    continue;
                }
                int poids = liaison.dureeConnue() ? liaison.dureeMinutes() : 0;
                int candidate = courante.distance() + poids;
                Integer actuelle = distance.get(voisin);
                if (actuelle == null || candidate < actuelle) {
                    distance.put(voisin, candidate);
                    predecesseur.put(voisin, lieu);
                    inconnueSurChemin.put(voisin, inconnueSurChemin.get(lieu) || !liaison.dureeConnue());
                    file.add(new Entree(voisin, candidate));
                }
            }
        }

        if (!fixes.contains(arrivee)) {
            return Optional.empty();
        }
        return Optional.of(new Trajet(
                reconstruire(predecesseur, depart, arrivee),
                distance.get(arrivee),
                inconnueSurChemin.get(arrivee)
        ));
    }

    private static List<String> reconstruire(Map<String, String> predecesseur, String depart, String arrivee) {
        List<String> etapes = new ArrayList<>();
        String courant = arrivee;
        etapes.add(courant);
        while (!courant.equals(depart)) {
            courant = predecesseur.get(courant);
            etapes.add(courant);
        }
        Collections.reverse(etapes);
        return etapes;
    }
}
