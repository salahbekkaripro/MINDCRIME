package fr.miage.mindcrime;

import fr.miage.mindcrime.moteur.deduction.investigation.ClasseurIndices;
import fr.miage.mindcrime.moteur.deduction.investigation.IndiceInvestigation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Comparaison d'un seul examen, sur distributions synthétiques connues. */
class ComparaisonStrategiesIndiceTest {
    private record Cas(String nom, List<String> candidats, List<IndiceInvestigation> indices,
                       String choixShannon, String choixMinimax) { }
    private record Mesure(double gain, double moyenneRestante, int pireRestant) { }

    private static Cas cas(String nom, String shannon, String minimax, int[]... partitions) {
        int h = Arrays.stream(partitions[0]).sum();
        var candidats = java.util.stream.IntStream.range(0, h).mapToObj(i -> "C" + i).toList();
        var indices = new ArrayList<IndiceInvestigation>();
        for (int i = 0; i < partitions.length; i++) {
            assertEquals(h, Arrays.stream(partitions[i]).sum());
            Map<String, String> predictions = new LinkedHashMap<>();
            int c = 0;
            for (int groupe = 0; groupe < partitions[i].length; groupe++) {
                for (int j = 0; j < partitions[i][groupe]; j++) {
                    predictions.put(candidats.get(c++), "R" + groupe);
                }
            }
            String id = "I-0" + (i + 1);
            indices.add(new IndiceInvestigation(id, Arrays.toString(partitions[i]), predictions));
        }
        return new Cas(nom, candidats, indices, shannon, minimax);
    }

    private static Mesure mesurer(Cas cas, IndiceInvestigation indice) {
        if (indice == null) return new Mesure(0, cas.candidats().size(), cas.candidats().size());
        Map<String, Integer> groupes = new java.util.HashMap<>();
        for (String candidat : cas.candidats()) groupes.merge(indice.predictions().get(candidat), 1, Integer::sum);
        double gain = 0;
        double moyenne = 0;
        int pire = 0;
        for (int taille : groupes.values()) {
            double p = (double) taille / cas.candidats().size();
            gain -= p * Math.log(p) / Math.log(2);
            moyenne += p * taille;
            pire = Math.max(pire, taille);
        }
        return new Mesure(gain, moyenne, pire);
    }

    private static String minimax(Cas cas) {
        // Même départage par identifiant que Shannon ; arrêt si aucun progrès possible.
        return cas.indices().stream().filter(i -> mesurer(cas, i).pireRestant() < cas.candidats().size())
                .min(Comparator.<IndiceInvestigation>comparingInt(i -> mesurer(cas, i).pireRestant())
                        .thenComparing(IndiceInvestigation::id))
                .map(IndiceInvestigation::id).orElse(null);
    }

    private static Mesure hasard(Cas cas) {
        // Espérance exacte d'un tirage uniforme entre les indices, sans bruit de simulation.
        var mesures = cas.indices().stream().map(i -> mesurer(cas, i)).toList();
        return new Mesure(mesures.stream().mapToDouble(Mesure::gain).average().orElse(0),
                mesures.stream().mapToDouble(Mesure::moyenneRestante).average().orElse(cas.candidats().size()),
                mesures.stream().mapToInt(Mesure::pireRestant).max().orElse(cas.candidats().size()));
    }

    private static Mesure choix(Cas cas, String id) {
        return mesurer(cas, cas.indices().stream().filter(i -> i.id().equals(id)).findFirst().orElse(null));
    }

    private static String ligne(String strategie, String choix, Mesure m) {
        return String.format(Locale.ROOT, "| %s | %s | %.3f | %.3f | %d |%n",
                strategie, choix, m.gain(), m.moyenneRestante(), m.pireRestant());
    }

    @Test
    void compareLesTroisStrategiesEtExposeLeursCompromis() throws Exception {
        var cas = List.of(
                cas("Équilibre — 4 candidats", "I-01", "I-01", new int[]{2, 2}, new int[]{3, 1}, new int[]{4}),
                cas("Asymétrie — 12 candidats", "I-01", "I-02", new int[]{6, 1, 1, 1, 1, 1, 1}, new int[]{4, 4, 4}),
                cas("Objectifs différents — 12 candidats", "I-01", "I-02", new int[]{7, 1, 1, 1, 1, 1}, new int[]{4, 4, 4}),
                cas("Catalogue jouable D5 — 4 candidats", "I-01", "I-01", new int[]{2, 2}, new int[]{2, 2}, new int[]{3, 1}),
                cas("Aucun indice discriminant — 4 candidats", null, null, new int[]{4}, new int[]{4}));
        var rapport = new StringBuilder("# Comparaison D5 R3 : Shannon, minimax et hasard\n\n")
                .append("Résultat généré par `ComparaisonStrategiesIndiceTest`. Cinq scénarios synthétiques, ")
                .append("candidats équiprobables, réponses déterministes, examens de même coût et un seul examen. ")
                .append("Le vrai candidat n'intervient dans aucune stratégie.\n\n")
                .append("Shannon utilise le classeur de production. Minimax minimise la taille du pire groupe ; ")
                .append("les deux départagent par identifiant et s'arrêtent en l'absence de gain possible. ")
                .append("Le hasard effectue un examen choisi uniformément parmi tous les indices disponibles. ")
                .append("Sa ligne donne l'espérance exacte sur tous ces choix, pas une simulation ni un tirage particulier.\n\n")
                .append("La moyenne restante vaut Σ(nᵢ²/H). Le gain en bits est l'entropie des réponses possibles. ")
                .append("Le pire cas du hasard prend le maximum sur les choix ET les réponses possibles. ")
                .append("Sans examen recommandé, les H candidats restent.\n\n");
        for (var c : cas) {
            var classement = new ClasseurIndices().classer(c.candidats(), c.indices(), true);
            assertEquals(c.choixShannon(), classement.recommande());
            assertEquals(c.choixMinimax(), minimax(c));
            for (var score : classement.scores()) assertEquals(choix(c, score.indiceId()).gain(), score.gainBits(), 1e-10);
            rapport.append("## ").append(c.nom()).append("\n\n");
            for (var i : c.indices()) rapport.append("- ").append(i.id()).append(" : ").append(i.titre()).append("\n");
            rapport.append("\n| Stratégie | Choix | Gain attendu (bits) | Candidats restants en moyenne | Pire nombre restant |\n")
                    .append("| --- | --- | ---: | ---: | ---: |\n")
                    .append(ligne("Shannon", c.choixShannon() == null ? "Aucun" : c.choixShannon(), choix(c, c.choixShannon())))
                    .append(ligne("Minimax", c.choixMinimax() == null ? "Aucun" : c.choixMinimax(), choix(c, c.choixMinimax())))
                    .append(ligne("Hasard uniforme", "Tous équiprobables", hasard(c))).append("\n");
        }
        var equilibre = cas.get(0);
        assertEquals(2, choix(equilibre, "I-01").moyenneRestante(), 1e-10);
        assertEquals(17.0 / 6, hasard(equilibre).moyenneRestante(), 1e-10);
        var contreExemple = cas.get(2);
        assertEquals(4.5, choix(contreExemple, "I-01").moyenneRestante(), 1e-10);
        assertEquals(4, choix(contreExemple, "I-02").moyenneRestante(), 1e-10);
        assertTrue(choix(contreExemple, "I-01").gain() > choix(contreExemple, "I-02").gain());
        rapport.append("## Interprétation et limites\n\n")
                .append("Shannon optimise l'information moyenne, minimax la garantie du pire cas. ")
                .append("Sur l'équilibre, ils choisissent le même indice et évitent les choix inutiles possibles au hasard. ")
                .append("Sur l'asymétrie, Shannon préfère les réponses qui isolent parfois immédiatement un candidat, ")
                .append("mais son pire groupe est plus grand. Le troisième scénario montre même une moyenne de ")
                .append("candidats restants moins bonne avec Shannon (4,5 contre 4) malgré un meilleur gain en bits. ")
                .append("Il serait donc faux d'affirmer que Shannon minimise toujours le nombre moyen de candidats restants.\n\n")
                .append("Ces cinq cas, dont la partition du catalogue jouable, illustrent des compromis ; ils ne prouvent pas une supériorité générale, ")
                .append("ne mesurent pas la durée réelle du programme et n'évaluent pas une suite complète d'examens. ")
                .append("Aucun solveur externe n'a été testé. Shannon reste retenu pour le besoin R1 : choisir ")
                .append("le prochain indice selon son gain d'information, avec un résultat explicable.\n");
        Files.writeString(Path.of("target", "comparaison-d5-r3.md"), rapport);
    }
}
