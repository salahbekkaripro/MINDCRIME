package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.modele.Lieu;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VerificateurEmploiDuTempsTest {

    private final VerificateurEmploiDuTemps verificateur = new VerificateurEmploiDuTemps(new CalculateurTrajet());

    private static EtapeEmploiDuTemps etape(String lieu, String auPlusTot, String auPlusTard, int sejour) {
        return new EtapeEmploiDuTemps(lieu, LocalTime.parse(auPlusTot), LocalTime.parse(auPlusTard), sejour);
    }

    private static EmploiDuTemps emploi(EtapeEmploiDuTemps... etapes) {
        return new EmploiDuTemps(List.of(etapes));
    }

    // L1 Salon, L2 Bibliotheque, L3 Cuisine, L4 Jardin, L5 Bureau, L6 Cave (voir ReseauDemonstration)
    static final EmploiDuTemps ALICE = emploi(
            etape("L5", "20:00", "20:00", 10), etape("L3", "20:10", "20:20", 5), etape("L1", "20:35", "20:40", 0));
    static final EmploiDuTemps BRUNO = emploi(
            etape("L1", "20:00", "20:00", 20), etape("L5", "20:20", "20:23", 10), etape("L2", "20:40", "20:50", 0));
    static final EmploiDuTemps CHLOE = emploi(
            etape("L4", "20:00", "20:00", 0), etape("L6", "20:05", "20:10", 10), etape("L3", "20:30", "20:45", 0));

    @Test
    void aliceEstCompatibleAvecAttenteAuSalon() {
        VerificationEmploiDuTemps r = verificateur.verifier(ReseauDemonstration.manoir(), ALICE);

        assertThat(r.statut()).isEqualTo(StatutDeplacement.COMPATIBLE);
        assertThat(r.etapeDecisive()).isNull();
        assertThat(r.etapes()).extracting(VerificationEtape::arriveeProuveeMinutes)
                .containsExactly(20 * 60, 20 * 60 + 19, 20 * 60 + 28);
        assertThat(r.etapes().get(2).attenteMinutes()).isEqualTo(7);
        assertThat(r.etapes().get(1).trajetConnu().etapes()).containsExactly("L5", "L2", "L1", "L3");
    }

    @Test
    void brunoEstIncompatibleALEtapeDeuxEtLAnalyseSArrete() {
        VerificationEmploiDuTemps r = verificateur.verifier(ReseauDemonstration.manoir(), BRUNO);

        assertThat(r.statut()).isEqualTo(StatutDeplacement.INCOMPATIBLE);
        assertThat(r.etapeDecisive()).isEqualTo(2);
        assertThat(r.etapes()).hasSize(2);
        assertThat(r.etapesNonEvaluees()).isEqualTo(1);
        assertThat(r.etapes().get(1).arriveeMinimaleMinutes()).isEqualTo(20 * 60 + 25);
        assertThat(r.motif()).contains("20:25").contains("20:23");
    }

    @Test
    void chloeEstNonVerifiableACauseDeLaLiaisonInconnue() {
        VerificationEmploiDuTemps r = verificateur.verifier(ReseauDemonstration.manoir(), CHLOE);

        assertThat(r.statut()).isEqualTo(StatutDeplacement.NON_VERIFIABLE);
        assertThat(r.etapeDecisive()).isEqualTo(2);
        assertThat(r.etapes()).extracting(VerificationEtape::statut).containsExactly(
                StatutDeplacement.COMPATIBLE, StatutDeplacement.NON_VERIFIABLE, StatutDeplacement.NON_VERIFIABLE);
        assertThat(r.etapes().get(1).arriveeMinimaleMinutes()).isEqualTo(20 * 60);
        assertThat(r.etapes().get(2).arriveeProuveeMinutes()).isNull();
        // borne : départ de la Cave à max(20:00, 20:05) + 10 = 20:15, puis 5 min jusqu'à la Cuisine
        assertThat(r.etapes().get(2).arriveeMinimaleMinutes()).isEqualTo(20 * 60 + 20);
    }

    @Test
    void uneEtapeNonProuveePeutEncoreEtreSuivieDUneIncompatibilite() {
        EmploiDuTemps emploi = emploi(etape("L4", "20:00", "20:00", 0), etape("L6", "20:05", "20:10", 10),
                etape("L5", "20:16", "20:18", 0));
        // borne : départ de la Cave à 20:15 ; Cave -> Bureau au mieux 0 (Cave-Jardin) + 10 = 20:25 > 20:18
        VerificationEmploiDuTemps r = verificateur.verifier(ReseauDemonstration.manoir(), emploi);
        assertThat(r.statut()).isEqualTo(StatutDeplacement.INCOMPATIBLE);
        assertThat(r.etapeDecisive()).isEqualTo(3);
    }

    @Test
    void uneSeuleEtapeEstCompatible() {
        VerificationEmploiDuTemps r = verificateur.verifier(ReseauDemonstration.manoir(),
                emploi(etape("L2", "21:00", "21:30", 15)));
        assertThat(r.statut()).isEqualTo(StatutDeplacement.COMPATIBLE);
        assertThat(r.etapes()).hasSize(1);
    }

    @Test
    void resterSurPlaceEnchaineLesFenetres() {
        EmploiDuTemps emploi = emploi(etape("L1", "20:00", "20:00", 30), etape("L1", "20:10", "20:40", 0));
        VerificationEmploiDuTemps r = verificateur.verifier(ReseauDemonstration.manoir(), emploi);
        assertThat(r.statut()).isEqualTo(StatutDeplacement.COMPATIBLE);
        assertThat(r.etapes().get(1).arriveeProuveeMinutes()).isEqualTo(20 * 60 + 30);
    }

    @Test
    void unReseauIncompletNeConclutJamaisALImpossibilite() {
        VerificationEmploiDuTemps r = verificateur.verifier(ReseauDemonstration.manoirIncomplet(), BRUNO);
        assertThat(r.statut()).isEqualTo(StatutDeplacement.NON_VERIFIABLE);

        ReseauLieux ilots = new ReseauLieux("ILOTS", "Ilots", false,
                List.of(new Lieu("A", "A"), new Lieu("B", "B"), new Lieu("C", "C")), List.of());
        VerificationEmploiDuTemps sansChemin = verificateur.verifier(ilots,
                emploi(etape("A", "20:00", "20:00", 0), etape("B", "20:00", "23:00", 0), etape("C", "20:00", "23:00", 0)));
        assertThat(sansChemin.statut()).isEqualTo(StatutDeplacement.NON_VERIFIABLE);
        assertThat(sansChemin.etapes()).hasSize(3);
    }

    @Test
    void aucunCheminDansUnReseauCompletEstIncompatible() {
        ReseauLieux ilots = new ReseauLieux("ILOTS", "Ilots", true,
                List.of(new Lieu("A", "A"), new Lieu("B", "B")), List.of());
        VerificationEmploiDuTemps r = verificateur.verifier(ilots,
                emploi(etape("A", "20:00", "20:00", 0), etape("B", "20:00", "23:00", 0)));
        assertThat(r.statut()).isEqualTo(StatutDeplacement.INCOMPATIBLE);
        assertThat(r.motif()).contains("Aucun chemin");
    }

    @Test
    void refuseLesSaisiesInvalides() {
        assertThatThrownBy(() -> etape("L1", "21:00", "20:59", 0)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inversee");
        assertThatThrownBy(() -> etape("L1", "21:00", "21:30", -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new EmploiDuTemps(List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> verificateur.verifier(ReseauDemonstration.manoir(),
                emploi(etape("L1", "20:00", "20:00", 0), etape("X", "20:00", "21:00", 0))))
                .isInstanceOf(LieuInconnuException.class);
    }

    /**
     * Propriété : sur des réseaux complets à durées connues et des emplois du temps aléatoires (graine fixe),
     * le verdict est celui d'une programmation dynamique minute par minute sur les distances de
     * Floyd-Warshall, qui explore toutes les heures d'arrivée possibles au lieu de la seule plus tôt.
     */
    @Test
    void egaleUneProgrammationDynamiqueMinuteParMinute() {
        Random hasard = new Random(20261215L);
        int infini = 1_000_000;
        for (int essai = 0; essai < 300; essai++) {
            int n = 2 + hasard.nextInt(6);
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
                    if (hasard.nextDouble() < 0.5) {
                        int d = hasard.nextInt(16);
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

            int k = 1 + hasard.nextInt(6);
            int[] lieuIdx = new int[k];
            List<EtapeEmploiDuTemps> etapes = new ArrayList<>();
            for (int e = 0; e < k; e++) {
                lieuIdx[e] = hasard.nextInt(n);
                int ouverture = 20 * 60 + hasard.nextInt(90);
                int fermeture = ouverture + hasard.nextInt(30);
                etapes.add(new EtapeEmploiDuTemps("P" + lieuIdx[e], LocalTime.of(ouverture / 60, ouverture % 60),
                        LocalTime.of(fermeture / 60, fermeture % 60), hasard.nextInt(16)));
            }
            VerificationEmploiDuTemps resultat = verificateur.verifier(reseau, new EmploiDuTemps(etapes));

            // Référence : ensembles d'heures d'arrivée possibles à chaque étape
            int premierBlocage = -1;
            boolean[] possibles = new boolean[3000];
            for (int t = etapes.getFirst().ouvertureMinutes(); t <= etapes.getFirst().fermetureMinutes(); t++) {
                possibles[t] = true;
            }
            for (int e = 1; e < k && premierBlocage < 0; e++) {
                EtapeEmploiDuTemps prec = etapes.get(e - 1);
                EtapeEmploiDuTemps cour = etapes.get(e);
                int d = dist[lieuIdx[e - 1]][lieuIdx[e]];
                boolean[] suivants = new boolean[3000];
                boolean auMoins = false;
                for (int t = 0; t < 3000; t++) {
                    if (!possibles[t] || d >= infini) {
                        continue;
                    }
                    int depart = Math.max(t, prec.ouvertureMinutes()) + prec.dureeSurPlaceMinutes();
                    for (int arrivee = depart + d; arrivee <= cour.fermetureMinutes(); arrivee++) {
                        suivants[arrivee] = true;
                    }
                }
                for (boolean b : suivants) {
                    if (b) {
                        auMoins = true;
                        break;
                    }
                }
                if (!auMoins) {
                    premierBlocage = e + 1;
                }
                possibles = suivants;
            }

            if (premierBlocage < 0) {
                assertThat(resultat.statut()).as("essai %d", essai).isEqualTo(StatutDeplacement.COMPATIBLE);
            } else {
                assertThat(resultat.statut()).as("essai %d", essai).isEqualTo(StatutDeplacement.INCOMPATIBLE);
                assertThat(resultat.etapeDecisive()).as("essai %d", essai).isEqualTo(premierBlocage);
            }
        }
    }
}
