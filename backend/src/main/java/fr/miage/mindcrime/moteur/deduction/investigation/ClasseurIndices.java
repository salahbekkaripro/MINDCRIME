package fr.miage.mindcrime.moteur.deduction.investigation;
import java.util.*;
/** Gain de Shannon, modèle uniforme, calcul sans connaissance du résultat effectif. */
public final class ClasseurIndices {
    public record Score(String indiceId, String titre, Double gainBits, Map<String,Integer> groupes, String statut) { }
    public record Classement(String statut, String recommande, List<Score> scores, String methode) { }
    public Classement classer(List<String> candidats, List<IndiceInvestigation> indices, boolean exhaustive) {
        if (!exhaustive) throw new IllegalArgumentException("Analyse incomplète");
        if (new HashSet<>(candidats).size() != candidats.size() || candidats.stream().anyMatch(s -> s == null || s.isBlank()))
            throw new IllegalArgumentException("Candidats invalides");
        Set<String> ids = new HashSet<>();
        for (var i : indices) if (!ids.add(i.id())) throw new IllegalArgumentException("Indice dupliqué");
        var scores = new ArrayList<Score>();
        if (candidats.size() > 1) for (var i : indices) {
            var groupes = new HashMap<String,Integer>();
            boolean complet = true;
            for (var c : candidats) {
                String reponse = i.predictions().get(c);
                if (reponse == null) { complet = false; break; }
                groupes.merge(reponse, 1, Integer::sum);
            }
            if (!complet) { scores.add(new Score(i.id(), i.titre(), null, Map.of(), "NON_ESTIMABLE")); continue; }
            // Compter les tailles évite un tri par indice et rend la somme stable
            // lorsque l'ordre des candidats ou des réponses change.
            int[] tailles = new int[candidats.size() + 1];
            for (int n : groupes.values()) tailles[n]++;
            double reste = 0;
            for (int n = 1; n < tailles.length; n++) {
                if (tailles[n] > 0) reste += tailles[n] * (double)n / candidats.size() * log2(n);
            }
            double gain = Math.max(0, log2(candidats.size()) - reste);
            scores.add(new Score(i.id(), i.titre(), gain, Collections.unmodifiableMap(groupes), "ESTIMABLE"));
        }
        scores.sort(Comparator.comparing(Score::gainBits, Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(Score::indiceId));
        String recommande = scores.stream().filter(s -> s.gainBits() != null && s.gainBits() > 1e-12)
                .map(Score::indiceId).findFirst().orElse(null);
        String statut = candidats.isEmpty() ? "AUCUN_CANDIDAT" : candidats.size() == 1 ? "UN_CANDIDAT"
                : recommande == null ? "AUCUN_INDICE_DISCRIMINANT" : "RECOMMANDATION";
        return new Classement(statut, recommande, List.copyOf(scores), "SHANNON_UNIFORME_V1");
    }
    private static double log2(int n) { return Math.log(n) / Math.log(2); }
}
