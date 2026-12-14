package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.modele.Lieu;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class VerificateurAlibiTest {

    private final VerificateurAlibi alibi =
            new VerificateurAlibi(new VerificateurEmploiDuTemps(new CalculateurTrajet()));

    private static final SceneDeCrime JARDIN_2030 = new SceneDeCrime("L4", LocalTime.of(20, 30));

    private static EtapeEmploiDuTemps etape(String lieu, String tot, String tard, int sejour) {
        return new EtapeEmploiDuTemps(lieu, LocalTime.parse(tot), LocalTime.parse(tard), sejour);
    }

    @Test
    void aliceAUnAlibiSolide() {
        // Bureau jusqu'à 20:30, or Bureau -> Jardin prend au moins 10 min
        EmploiDuTemps alice = new EmploiDuTemps(List.of(etape("L5", "20:20", "20:20", 10),
                etape("L3", "20:40", "20:50", 0)));
        ResultatAlibi r = alibi.tester(ReseauDemonstration.manoir(), alice, JARDIN_2030);
        assertThat(r.statut()).isEqualTo(StatutAlibi.SOLIDE);
        assertThat(r.positionPassage()).isNull();
    }

    @Test
    void brunoPouvaitPasserParLeJardin() {
        // Salon 20:15 -> Jardin (6 min, attente jusqu'à 20:30) -> Cuisine (10 min) à 20:40
        EmploiDuTemps bruno = new EmploiDuTemps(List.of(etape("L1", "20:15", "20:15", 0),
                etape("L3", "20:40", "20:50", 0)));
        ResultatAlibi r = alibi.tester(ReseauDemonstration.manoir(), bruno, JARDIN_2030);
        assertThat(r.statut()).isEqualTo(StatutAlibi.COUPABLE_POSSIBLE);
        assertThat(r.positionPassage()).isEqualTo(1);
        assertThat(r.motif()).contains("entre L1 et L3");
    }

    @Test
    void uneDureeInconnueNInnocenteJamais() {
        // Cave à 20:25 : Cave -> Jardin a une durée inconnue (au mieux 0 min)
        EmploiDuTemps chloe = new EmploiDuTemps(List.of(etape("L6", "20:25", "20:25", 0),
                etape("L3", "20:45", "20:55", 0)));
        ResultatAlibi r = alibi.tester(ReseauDemonstration.manoir(), chloe, JARDIN_2030);
        assertThat(r.statut()).isEqualTo(StatutAlibi.NON_VERIFIABLE);
    }

    @Test
    void unEmploiDuTempsImpossibleNeProtegePersonne() {
        EmploiDuTemps menteur = new EmploiDuTemps(List.of(etape("L1", "20:00", "20:00", 20),
                etape("L5", "20:20", "20:23", 0)));
        ResultatAlibi r = alibi.tester(ReseauDemonstration.manoir(), menteur, JARDIN_2030);
        assertThat(r.statut()).isEqualTo(StatutAlibi.COUPABLE_POSSIBLE);
        assertThat(r.motif()).contains("lui-meme impossible");
    }

    @Test
    void etreSurLaSceneAvantOuApresEstPrisEnCompte() {
        // Seule étape : Cuisine à 20:45 ; Jardin -> Cuisine = 10 min, donc passage possible avant
        EmploiDuTemps seul = new EmploiDuTemps(List.of(etape("L3", "20:45", "20:45", 0)));
        assertThat(alibi.tester(ReseauDemonstration.manoir(), seul, JARDIN_2030).positionPassage()).isZero();

        // Seule étape : Salon à 20:00, puis rien de déclaré : il a le temps d'aller au Jardin
        EmploiDuTemps avant = new EmploiDuTemps(List.of(etape("L1", "20:00", "20:00", 5)));
        ResultatAlibi apres = alibi.tester(ReseauDemonstration.manoir(), avant, JARDIN_2030);
        assertThat(apres.statut()).isEqualTo(StatutAlibi.COUPABLE_POSSIBLE);
        assertThat(apres.positionPassage()).isEqualTo(1);
    }

    /**
     * Propriété : sur des réseaux complets à durées connues (graine fixe), l'alibi est SOLIDE si et seulement
     * si aucune insertion de la scène n'est réalisable, ce que calcule indépendamment une programmation
     * dynamique minute par minute sur les distances de Floyd-Warshall.
     */
    @Test
    void solideSiEtSeulementSiAucunPassageRealisable() {
        Random hasard = new Random(20261219L);
        int infini = 1_000_000;
        for (int essai = 0; essai < 300; essai++) {
            int n = 2 + hasard.nextInt(5);
            List<Lieu> lieux = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                lieux.add(new Lieu("P" + i, "Lieu " + i));
            }
            int[][] dist = new int[n][n];
            for (int[] ligne : dist) {
                Arrays.fill(ligne, infini);
            }
            List<Liaison> liaisons = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                dist[i][i] = 0;
                for (int j = i + 1; j < n; j++) {
                    if (hasard.nextDouble() < 0.6) {
                        int d = 1 + hasard.nextInt(15);
                        liaisons.add(new Liaison("P" + i, "P" + j, d));
                        dist[i][j] = d;
                        dist[j][i] = d;
                    }
                }
            }
            for (int k = 0; k < n; k++) {
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
                    }
                }
            }
            ReseauLieux reseau = new ReseauLieux("R" + essai, "Aleatoire", true, lieux, liaisons);

            int k = 1 + hasard.nextInt(4);
            List<EtapeEmploiDuTemps> etapes = new ArrayList<>();
            List<Integer> idx = new ArrayList<>();
            int base = 20 * 60;
            for (int e = 0; e < k; e++) {
                int lieu = hasard.nextInt(n);
                int ouverture = base + hasard.nextInt(25);
                int fermeture = ouverture + hasard.nextInt(15);
                base = ouverture + 10;
                idx.add(lieu);
                etapes.add(new EtapeEmploiDuTemps("P" + lieu, LocalTime.of(ouverture / 60, ouverture % 60),
                        LocalTime.of(fermeture / 60, fermeture % 60), hasard.nextInt(10)));
            }
            int lieuScene = hasard.nextInt(n);
            int heureScene = 20 * 60 + hasard.nextInt(90);
            SceneDeCrime scene = new SceneDeCrime("P" + lieuScene, LocalTime.of(heureScene / 60, heureScene % 60));

            ResultatAlibi resultat = alibi.tester(reseau, new EmploiDuTemps(etapes), scene);

            boolean declareRealisable = realisable(etapes, idx, dist, infini);
            boolean passagePossible = false;
            for (int pos = 0; pos <= k && !passagePossible; pos++) {
                List<EtapeEmploiDuTemps> avec = new ArrayList<>(etapes);
                List<Integer> avecIdx = new ArrayList<>(idx);
                avec.add(pos, new EtapeEmploiDuTemps(scene.lieuId(), scene.heure(), scene.heure(), 0));
                avecIdx.add(pos, lieuScene);
                passagePossible = realisable(avec, avecIdx, dist, infini);
            }
            for (int i = 0; i < k && !passagePossible; i++) {
                EtapeEmploiDuTemps e = etapes.get(i);
                if (idx.get(i) != lieuScene) continue;
                for (int t = e.ouvertureMinutes(); t <= e.fermetureMinutes() && !passagePossible; t++) {
                    if (t <= heureScene && heureScene <= t + e.dureeSurPlaceMinutes()) {
                        var horaire = LocalTime.ofSecondOfDay(t * 60L);
                        var fixes = new ArrayList<>(etapes);
                        fixes.set(i, new EtapeEmploiDuTemps(e.lieuId(), horaire, horaire, e.dureeSurPlaceMinutes()));
                        passagePossible = realisable(fixes, idx, dist, infini);
                    }
                }
            }
            StatutAlibi attendu = !declareRealisable || passagePossible ? StatutAlibi.COUPABLE_POSSIBLE : StatutAlibi.SOLIDE;
            assertThat(resultat.statut()).as("essai %d", essai).isEqualTo(attendu);
        }
    }

    /** Programmation dynamique : ensemble des heures d'arrivée possibles à chaque étape. */
    private static boolean realisable(List<EtapeEmploiDuTemps> etapes, List<Integer> idx, int[][] dist, int infini) {
        boolean[] possibles = new boolean[3000];
        for (int t = etapes.getFirst().ouvertureMinutes(); t <= etapes.getFirst().fermetureMinutes(); t++) {
            possibles[t] = true;
        }
        for (int e = 1; e < etapes.size(); e++) {
            EtapeEmploiDuTemps prec = etapes.get(e - 1);
            int d = dist[idx.get(e - 1)][idx.get(e)];
            boolean[] suivants = new boolean[3000];
            boolean auMoins = false;
            for (int t = 0; t < 3000 && d < infini; t++) {
                if (!possibles[t]) {
                    continue;
                }
                int depart = Math.max(t, prec.ouvertureMinutes()) + prec.dureeSurPlaceMinutes();
                for (int arrivee = depart + d; arrivee <= etapes.get(e).fermetureMinutes(); arrivee++) {
                    suivants[arrivee] = true;
                    auMoins = true;
                }
            }
            if (!auMoins) {
                return false;
            }
            possibles = suivants;
        }
        return true;
    }
}
