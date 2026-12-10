package fr.miage.mindcrime.moteur.interrogatoire;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * D4-B (mode Alibi) : le détective choisit la question qui a le plus de chances
 * de prendre le joueur en défaut. Le joueur incarne le coupable ; le détective
 * connaît des preuves que le joueur ne voit pas.
 * <p>
 * Algorithme : expectimax de profondeur k (k = nombre de questions calculées à l'avance).
 * <ul>
 *   <li>nœud MAX : le détective choisit un instant pas encore demandé ;</li>
 *   <li>nœud HASARD : le joueur répond par un lieu, selon {@link ModeleJoueur} ;</li>
 *   <li>utilité : 1 si la réponse démasque le joueur, 0 s'il tient jusqu'au bout.</li>
 * </ul>
 * La valeur d'un état est donc la probabilité de démasquer le joueur en k questions au plus.
 * <p>
 * Complexité : O((n × p)^k × (f + k)) en temps (n instants, p lieux, f preuves sur le suspect :
 * chaque feuille vérifie les preuves et les réponses déjà données), O(k² + f) en mémoire
 * (2k appels empilés, chacun avec un état d'au plus k réponses).
 */
public class StrategieDetective {

    private static final double EGALITE = 1e-9;

    private final ScenarioInterrogatoire scenario;
    private final List<Preuve> preuves;
    private final ModeleJoueur modele;

    public StrategieDetective(ScenarioInterrogatoire scenario, String suspectId, ModeleJoueur modele) {
        this.scenario = Objects.requireNonNull(scenario, "scenario ne peut pas etre null");
        this.modele = Objects.requireNonNull(modele, "modele ne peut pas etre null");
        if (scenario.suspect(suspectId).isEmpty()) {
            throw new IllegalArgumentException("suspect inconnu : " + suspectId);
        }
        this.preuves = scenario.preuvesSur(suspectId);
    }

    /**
     * Racine de l'arbre : on calcule la valeur de chaque question possible et on garde la meilleure.
     * En cas d'égalité, l'instant le plus tôt est choisi (résultat reproductible).
     *
     * @param horizon nombre de questions calculées à l'avance (k ≥ 1)
     * @return vide s'il ne reste aucun instant à demander
     */
    public Optional<ConseilDetective> questionSuivante(EtatAlibi etat, int horizon) {
        if (horizon < 1) {
            throw new IllegalArgumentException("l'horizon doit etre au moins 1");
        }
        ConseilDetective meilleur = null;
        for (int instant : questionsPossibles(etat)) {
            double valeur = valeurHasard(etat, instant, horizon);
            if (meilleur == null || valeur > meilleur.probabiliteDemasquer() + EGALITE) {
                meilleur = new ConseilDetective(instant, valeur);
            }
        }
        return Optional.ofNullable(meilleur);
    }

    // ------------------------------------------------------------------------------------
    // Cœur de l'expectimax : nœud MAX (détective) et nœud HASARD (joueur).
    // ------------------------------------------------------------------------------------

    /**
     * Nœud MAX (le détective choisit).
     *
     * @param profondeur nombre de questions qu'il reste le droit de poser
     * @return la meilleure probabilité de démasquer le joueur depuis {@code etat} ;
     *         0 si {@code profondeur} vaut 0 ou s'il ne reste aucun instant à demander
     */
    double valeurMax(EtatAlibi etat, int profondeur) {
        if (profondeur == 0) {
            return 0;                                   // plus de question : le joueur s'en sort
        }
        double meilleur = 0;
        for (int instant : questionsPossibles(etat)) {
            double valeur = valeurHasard(etat, instant, profondeur);
            meilleur = Math.max(meilleur, valeur);      // MAX : le détective garde la meilleure question
        }
        return meilleur;
    }

    /**
     * Nœud HASARD (le joueur répond à « Où étiez-vous à {@code instant} ? »).
     *
     * @param profondeur nombre de questions qu'il reste le droit de poser, celle-ci comprise
     * @return la moyenne, sur les réponses de {@link ModeleJoueur#reponsesPossibles}, de :
     *         1 si la réponse démasque le joueur, sinon la valeur MAX de l'état suivant
     *         avec une question de moins ; 1 si le joueur n'a aucune réponse possible
     */
    double valeurHasard(EtatAlibi etat, int instant, int profondeur) {
        List<String> reponses = reponsesPossibles(etat, instant);
        if (reponses.isEmpty()) {
            return 1;                                   // aucune réponse possible : il est pris
        }
        double esperance = 0;
        for (String lieu : reponses) {
            Fait reponse = new Fait(lieu, instant);
            double valeur = demasque(reponse)
                    ? 1                                 // pris tout de suite
                    : valeurMax(etat.apres(reponse), profondeur - 1);  // sinon, question suivante
            esperance += valeur / reponses.size();      // HASARD : chaque réponse a la même probabilité
        }
        return esperance;
    }

    // ------------------------------------------------------------------------------------
    // Outils fournis (réutilisent les règles de D4-A).
    // ------------------------------------------------------------------------------------

    /** Instants de l'enquête pas encore demandés, du plus tôt au plus tard. */
    List<Integer> questionsPossibles(EtatAlibi etat) {
        Set<Integer> demandes = etat.instantsDemandes();
        return scenario.instants().stream().filter(t -> !demandes.contains(t)).sorted().toList();
    }

    /** Réponses que le modèle prête au joueur pour cet instant. */
    List<String> reponsesPossibles(EtatAlibi etat, int instant) {
        return modele.reponsesPossibles(scenario, etat, instant);
    }

    /** Une réponse démasque le joueur si elle contredit une preuve ou s'il avoue être sur le lieu du crime. */
    public boolean demasque(Fait reponse) {
        return aveu(reponse) || preuveContredite(reponse).isPresent();
    }

    public boolean aveu(Fait reponse) {
        return reponse.lieu().equals(scenario.lieuCrime()) && reponse.instant() == scenario.instantCrime();
    }

    /** Réponse passée du joueur que cette nouvelle réponse rend impossible (le joueur se contredit). */
    public Optional<Fait> reponseContredite(EtatAlibi etat, Fait reponse) {
        return etat.reponses().stream()
                .filter(f -> !SelecteurReponse.coherent(scenario.plan(), reponse.lieu(), reponse.instant(), List.of(f)))
                .findFirst();
    }

    /** Première preuve du détective que cette réponse contredit (règle de trajet de D4-A). */
    public Optional<Preuve> preuveContredite(Fait reponse) {
        return preuves.stream()
                .filter(p -> !SelecteurReponse.coherent(scenario.plan(), reponse.lieu(), reponse.instant(),
                        List.of(p.enFait())))
                .findFirst();
    }
}
