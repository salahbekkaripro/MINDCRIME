package fr.miage.mindcrime.moteur.chronologies;

import fr.miage.mindcrime.moteur.chronologies.CalculateurTrajet.PolitiqueDureeInconnue;
import fr.miage.mindcrime.moteur.modele.Lieu;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalculateurTrajetTest {

    private final CalculateurTrajet calculateur = new CalculateurTrajet();

    @Test
    void trouveLeTrajetMinimalPlutotQueLaLiaisonDirecte() {
        // Bureau -> Jardin : direct 10 min, via Bibliotheque et Salon 2 + 3 + 6 = 11 min
        Trajet trajet = calculateur.plusCourt(ReseauDemonstration.manoir(), "L5", "L4",
                PolitiqueDureeInconnue.IGNORER).orElseThrow();
        assertThat(trajet.etapes()).containsExactly("L5", "L4");
        assertThat(trajet.dureeMinutes()).isEqualTo(10);

        // Bureau -> Cuisine : 2 + 3 + 4 = 9 min, aucune liaison directe
        Trajet versCuisine = calculateur.plusCourt(ReseauDemonstration.manoir(), "L5", "L3",
                PolitiqueDureeInconnue.IGNORER).orElseThrow();
        assertThat(versCuisine.etapes()).containsExactly("L5", "L2", "L1", "L3");
        assertThat(versCuisine.dureeMinutes()).isEqualTo(9);
        assertThat(versCuisine.contientDureeInconnue()).isFalse();
    }

    @Test
    void memeLieuDonneUnTrajetDeDureeNulle() {
        Trajet trajet = calculateur.plusCourt(ReseauDemonstration.manoir(), "L1", "L1",
                PolitiqueDureeInconnue.IGNORER).orElseThrow();
        assertThat(trajet.etapes()).containsExactly("L1");
        assertThat(trajet.dureeMinutes()).isZero();
    }

    @Test
    void laPolitiqueDecideDeLUsageDesDureesInconnues() {
        ReseauLieux manoir = ReseauDemonstration.manoir();
        Trajet prouve = calculateur.plusCourt(manoir, "L1", "L6", PolitiqueDureeInconnue.IGNORER).orElseThrow();
        Trajet optimiste = calculateur.plusCourt(manoir, "L1", "L6", PolitiqueDureeInconnue.COMPTER_ZERO).orElseThrow();

        assertThat(prouve.etapes()).containsExactly("L1", "L3", "L6");
        assertThat(prouve.dureeMinutes()).isEqualTo(9);
        assertThat(optimiste.etapes()).containsExactly("L1", "L4", "L6");
        assertThat(optimiste.dureeMinutes()).isEqualTo(6);
        assertThat(optimiste.contientDureeInconnue()).isTrue();
    }

    @Test
    void renvoieVideQuandAucunChemin() {
        ReseauLieux deuxIlots = new ReseauLieux("ILOTS", "Deux ilots", true,
                List.of(new Lieu("A", "A"), new Lieu("B", "B"), new Lieu("C", "C")),
                List.of(new Liaison("A", "B", 4)));
        assertThat(calculateur.plusCourt(deuxIlots, "A", "C", PolitiqueDureeInconnue.COMPTER_ZERO)).isEmpty();
    }

    @Test
    void refuseUnLieuAbsentDuReseau() {
        assertThatThrownBy(() -> calculateur.plusCourt(ReseauDemonstration.manoir(), "L1", "L9",
                PolitiqueDureeInconnue.IGNORER))
                .isInstanceOf(LieuInconnuException.class)
                .hasMessageContaining("L9");
    }

    @Test
    void departageLesEgalitesDeFaconReproductible() {
        // A -> D par B ou par C, tous deux en 2 min : B est choisi (plus petit identifiant)
        ReseauLieux losange = new ReseauLieux("LOSANGE", "Losange", true,
                List.of(new Lieu("A", "A"), new Lieu("B", "B"), new Lieu("C", "C"), new Lieu("D", "D")),
                List.of(new Liaison("A", "C", 1), new Liaison("C", "D", 1),
                        new Liaison("A", "B", 1), new Liaison("B", "D", 1)));
        for (int i = 0; i < 5; i++) {
            Trajet trajet = calculateur.plusCourt(losange, "A", "D", PolitiqueDureeInconnue.IGNORER).orElseThrow();
            assertThat(trajet.etapes()).containsExactly("A", "B", "D");
        }
    }

    /**
     * Propriété : sur des graphes aléatoires à graine fixe, la durée trouvée par Dijkstra est égale
     * à celle calculée par Floyd-Warshall (référence O(V^3) indépendante), et le trajet renvoyé
     * emprunte bien des liaisons existantes dont la somme vaut la durée annoncée.
     */
    @Test
    void egaleFloydWarshallSurDesGraphesAleatoires() {
        Random hasard = new Random(20261124L);
        for (int essai = 0; essai < 200; essai++) {
            int n = 2 + hasard.nextInt(9);
            List<Lieu> lieux = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                lieux.add(new Lieu("P" + i, "Lieu " + i));
            }
            List<Liaison> liaisons = new ArrayList<>();
            int[][] dist = new int[n][n];
            int infini = Integer.MAX_VALUE / 4;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    dist[i][j] = i == j ? 0 : infini;
                }
            }
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (hasard.nextDouble() < 0.4) {
                        int duree = hasard.nextInt(15);
                        liaisons.add(new Liaison("P" + i, "P" + j, duree));
                        dist[i][j] = duree;
                        dist[j][i] = duree;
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
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    Optional<Trajet> trajet = calculateur.plusCourt(reseau, "P" + i, "P" + j,
                            PolitiqueDureeInconnue.IGNORER);
                    if (dist[i][j] >= infini) {
                        assertThat(trajet).as("essai %d, %d -> %d", essai, i, j).isEmpty();
                    } else {
                        assertThat(trajet).as("essai %d, %d -> %d", essai, i, j).isPresent();
                        assertThat(trajet.get().dureeMinutes()).isEqualTo(dist[i][j]);
                        assertThat(sommeDesLiaisons(reseau, trajet.get())).isEqualTo(dist[i][j]);
                    }
                }
            }
        }
    }

    private static int sommeDesLiaisons(ReseauLieux reseau, Trajet trajet) {
        int total = 0;
        List<String> etapes = trajet.etapes();
        for (int i = 0; i + 1 < etapes.size(); i++) {
            String de = etapes.get(i);
            String vers = etapes.get(i + 1);
            Liaison liaison = reseau.liaisonsDepuis(de).stream()
                    .filter(l -> l.autreExtremite(de).equals(vers))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Etape sans liaison : " + de + " -> " + vers));
            total += liaison.dureeMinutes();
        }
        return total;
    }
}
