package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Pièces du lieu de l'enquête et temps de trajet (en minutes) entre chaque paire de pièces.
 * La matrice est symétrique : aller de A à B prend le même temps que de B à A.
 */
public final class Plan {

    private final List<String> lieux;
    private final Map<String, Map<String, Integer>> trajets = new HashMap<>();

    public Plan(List<String> lieux) {
        this.lieux = List.copyOf(Objects.requireNonNull(lieux, "lieux ne peut pas etre null"));
        if (this.lieux.isEmpty()) {
            throw new IllegalArgumentException("le plan doit contenir au moins un lieu");
        }
        for (String lieu : this.lieux) {
            trajets.put(lieu, new HashMap<>());
            trajets.get(lieu).put(lieu, 0);
        }
    }

    /** Déclare un trajet dans les deux sens ; renvoie le plan pour enchaîner les appels. */
    public Plan relier(String a, String b, int minutes) {
        verifierLieu(a);
        verifierLieu(b);
        if (minutes < 0) {
            throw new IllegalArgumentException("un trajet ne peut pas etre negatif");
        }
        trajets.get(a).put(b, minutes);
        trajets.get(b).put(a, minutes);
        return this;
    }

    public int trajet(String a, String b) {
        verifierLieu(a);
        verifierLieu(b);
        Integer minutes = trajets.get(a).get(b);
        if (minutes == null) {
            throw new IllegalArgumentException("trajet non defini entre " + a + " et " + b);
        }
        return minutes;
    }

    public List<String> lieux() {
        return lieux;
    }

    public boolean contient(String lieu) {
        return trajets.containsKey(lieu);
    }

    private void verifierLieu(String lieu) {
        if (!trajets.containsKey(lieu)) {
            throw new IllegalArgumentException("lieu inconnu : " + lieu);
        }
    }
}
