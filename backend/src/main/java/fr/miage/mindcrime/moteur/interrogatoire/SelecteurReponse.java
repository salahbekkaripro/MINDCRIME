package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * F4 (D4) : choix de la réponse d'un suspect à « Où étiez-vous à tel instant ? ».
 * <p>
 * Un innocent dit la vérité. Le coupable dit la vérité si elle ne l'accuse pas ; sinon il ment,
 * sans contredire les faits connus (ses déclarations passées et les preuves révélées au joueur).
 * <p>
 * Algorithme : recherche avec retour arrière (backtracking) et anticipation de profondeur d.
 * Une réponse n'est retenue que si, après l'avoir ajoutée aux faits, il reste une réponse
 * acceptable aux instants voisins encore non couverts. Sinon on la retire et on essaie la suivante.
 * <p>
 * Complexité : O(p^(d+1) × f) en temps (p lieux, f faits connus), O(d + f) en mémoire.
 */
public class SelecteurReponse {

    public static final int PROFONDEUR_PAR_DEFAUT = 1;

    private final int profondeur;

    public SelecteurReponse() {
        this(PROFONDEUR_PAR_DEFAUT);
    }

    public SelecteurReponse(int profondeur) {
        if (profondeur < 0) {
            throw new IllegalArgumentException("la profondeur d'anticipation doit etre positive ou nulle");
        }
        this.profondeur = profondeur;
    }

    /**
     * @param faitsConnus déclarations passées du suspect et preuves révélées le concernant
     */
    public Reponse choisir(ScenarioInterrogatoire scenario, SuspectInterroge suspect,
                           int instant, List<Fait> faitsConnus) {
        return choisir(scenario, suspect, instant, faitsConnus, fait -> true);
    }

    /** Raccordement optionnel aux contraintes supplémentaires de la partie. */
    public Reponse choisir(ScenarioInterrogatoire scenario, SuspectInterroge suspect,
                           int instant, List<Fait> faitsConnus, Predicate<Fait> contrainte) {
        if (!scenario.instantValide(instant)) {
            throw new IllegalArgumentException("instant hors de l'enquete : " + instant);
        }
        String verite = suspect.lieuA(instant);

        // Étape 2 : un innocent dit toujours la vérité.
        if (!suspect.coupable()) {
            return new Reponse(verite, false);
        }

        // Étapes 1, 3 et 4 : on essaie les candidats dans l'ordre, la vérité d'abord.
        for (String candidat : candidats(scenario, verite)) {
            if (acceptable(scenario, candidat, instant, faitsConnus, profondeur, contrainte)) {
                return new Reponse(candidat, !candidat.equals(verite));
            }
        }

        // Étape 5 : aucun candidat ne tient.
        return Reponse.oubli();
    }

    /** La vérité en premier, puis les autres lieux par ordre alphabétique : résultat reproductible. */
    List<String> candidats(ScenarioInterrogatoire scenario, String verite) {
        List<String> autres = new ArrayList<>(scenario.plan().lieux());
        autres.remove(verite);
        autres.sort(String::compareTo);
        List<String> resultat = new ArrayList<>();
        resultat.add(verite);
        resultat.addAll(autres);
        return resultat;
    }

    /** Une réponse est acceptable si elle est cohérente, non accusatrice, et ne mène pas à une impasse. */
    boolean acceptable(ScenarioInterrogatoire scenario, String lieu, int instant,
                       List<Fait> faits, int profondeurRestante) {
        return acceptable(scenario, lieu, instant, faits, profondeurRestante, fait -> true);
    }

    boolean acceptable(ScenarioInterrogatoire scenario, String lieu, int instant,
                       List<Fait> faits, int profondeurRestante, Predicate<Fait> contrainte) {
        if (!contrainte.test(new Fait(lieu, instant)) || !coherent(scenario.plan(), lieu, instant, faits)) {
            return false;
        }
        if (accusatrice(scenario, lieu, instant)) {
            return false;
        }
        if (profondeurRestante == 0) {
            return true;
        }

        // Anticipation : on ajoute provisoirement la réponse aux faits…
        List<Fait> avecCandidat = new ArrayList<>(faits);
        avecCandidat.add(new Fait(lieu, instant));

        // …et chaque instant voisin non couvert doit garder au moins une réponse possible.
        for (int voisin : voisins(scenario, instant)) {
            if (couvert(voisin, avecCandidat)) {
                continue;
            }
            boolean existeUneSuite = false;
            for (String autre : scenario.plan().lieux()) {
                if (acceptable(scenario, autre, voisin, avecCandidat, profondeurRestante - 1, contrainte)) {
                    existeUneSuite = true;
                    break;
                }
            }
            if (!existeUneSuite) {
                return false; // retour arrière : ce candidat mène à une impasse
            }
        }
        return true;
    }

    /** Règle de cohérence : le suspect a le temps d'aller d'un fait à l'autre. */
    static boolean coherent(Plan plan, String lieu, int instant, List<Fait> faits) {
        for (Fait fait : faits) {
            int ecart = Math.abs(instant - fait.instant());
            if (plan.trajet(lieu, fait.lieu()) > ecart) {
                return false;
            }
        }
        return true;
    }

    /**
     * Règle d'accusation : dans la fenêtre du crime, la réponse laisse le temps d'être
     * sur le lieu du crime à l'heure du crime. Hors de la fenêtre, aucune réponse n'accuse.
     */
    static boolean accusatrice(ScenarioInterrogatoire scenario, String lieu, int instant) {
        int ecart = Math.abs(instant - scenario.instantCrime());
        if (ecart > scenario.fenetreCrimeMinutes()) {
            return false;
        }
        return scenario.plan().trajet(lieu, scenario.lieuCrime()) <= ecart;
    }

    private static List<Integer> voisins(ScenarioInterrogatoire scenario, int instant) {
        List<Integer> voisins = new ArrayList<>();
        for (int candidat : new int[] {instant - scenario.pasMinutes(), instant + scenario.pasMinutes()}) {
            if (scenario.instantValide(candidat)) {
                voisins.add(candidat);
            }
        }
        return voisins;
    }

    private static boolean couvert(int instant, List<Fait> faits) {
        return faits.stream().anyMatch(f -> f.instant() == instant);
    }
}
