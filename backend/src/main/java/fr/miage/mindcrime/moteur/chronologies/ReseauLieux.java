package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.modele.Lieu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Graphe non orienté de lieux reliés par des liaisons pondérées par une durée minimale.
 *
 * <p>Invariants vérifiés à la construction :</p>
 * <ul>
 *     <li>les identifiants de lieux sont uniques ;</li>
 *     <li>chaque liaison relie deux lieux du réseau ;</li>
 *     <li>deux lieux sont reliés par au plus une liaison directe ;</li>
 *     <li>les durées connues sont positives ou nulles (garanti par {@link Liaison}).</li>
 * </ul>
 *
 * <p>{@code complet} indique que toutes les liaisons directes existantes sont listées. Sans cette
 * garantie, l'absence de chemin ne prouve pas qu'un déplacement est impossible.</p>
 */
public final class ReseauLieux {

    private final String id;
    private final String nom;
    private final boolean complet;
    private final Map<String, Lieu> lieux;
    private final List<Liaison> liaisons;
    private final Map<String, List<Liaison>> adjacence;

    public ReseauLieux(String id, String nom, boolean complet, List<Lieu> lieux, List<Liaison> liaisons) {
        this.id = Objects.requireNonNull(id, "id ne peut pas etre null");
        this.nom = Objects.requireNonNull(nom, "nom ne peut pas etre null");
        this.complet = complet;
        Objects.requireNonNull(lieux, "lieux ne peut pas etre null");
        Objects.requireNonNull(liaisons, "liaisons ne peut pas etre null");

        Map<String, Lieu> index = new LinkedHashMap<>();
        for (Lieu lieu : lieux) {
            if (index.putIfAbsent(lieu.id(), lieu) != null) {
                throw new IllegalArgumentException("Lieu en double dans le reseau " + id + " : " + lieu.id());
            }
        }

        Map<String, List<Liaison>> voisins = new LinkedHashMap<>();
        index.keySet().forEach(lieuId -> voisins.put(lieuId, new ArrayList<>()));
        Set<String> paires = new HashSet<>();
        for (Liaison liaison : liaisons) {
            if (!index.containsKey(liaison.lieuA()) || !index.containsKey(liaison.lieuB())) {
                throw new IllegalArgumentException("Liaison vers un lieu absent du reseau " + id + " : "
                        + liaison.lieuA() + " - " + liaison.lieuB());
            }
            if (!paires.add(clePaire(liaison.lieuA(), liaison.lieuB()))) {
                throw new IllegalArgumentException("Liaison en double dans le reseau " + id + " : "
                        + liaison.lieuA() + " - " + liaison.lieuB());
            }
            voisins.get(liaison.lieuA()).add(liaison);
            voisins.get(liaison.lieuB()).add(liaison);
        }

        this.lieux = Collections.unmodifiableMap(index);
        this.liaisons = List.copyOf(liaisons);
        Map<String, List<Liaison>> figee = new LinkedHashMap<>();
        voisins.forEach((lieuId, liste) -> figee.put(lieuId, List.copyOf(liste)));
        this.adjacence = Collections.unmodifiableMap(figee);
    }

    private static String clePaire(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a;
    }

    public String id() {
        return id;
    }

    public String nom() {
        return nom;
    }

    public boolean complet() {
        return complet;
    }

    public List<Lieu> lieux() {
        return List.copyOf(lieux.values());
    }

    public List<Liaison> liaisons() {
        return liaisons;
    }

    public boolean contient(String lieuId) {
        return lieux.containsKey(lieuId);
    }

    public Optional<Lieu> lieu(String lieuId) {
        return Optional.ofNullable(lieux.get(lieuId));
    }

    /** Liaisons incidentes à un lieu du réseau, dans l'ordre de déclaration. */
    public List<Liaison> liaisonsDepuis(String lieuId) {
        List<Liaison> incidentes = adjacence.get(lieuId);
        if (incidentes == null) {
            throw new LieuInconnuException(id, lieuId);
        }
        return incidentes;
    }
}
