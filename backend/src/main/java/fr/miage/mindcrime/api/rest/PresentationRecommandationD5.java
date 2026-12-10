package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.moteur.deduction.investigation.ClasseurIndices.Classement;
import fr.miage.mindcrime.moteur.deduction.investigation.ClasseurIndices.Score;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Texte dérivé des partitions publiques, sans accès au résultat secret. */
public record PresentationRecommandationD5(
        String statut, String recommande, List<Score> scores, String methode, String explication) {

    public static PresentationRecommandationD5 depuis(Classement classement) {
        return new PresentationRecommandationD5(classement.statut(), classement.recommande(),
                classement.scores(), classement.methode(), expliquer(classement));
    }

    private static String expliquer(Classement classement) {
        if (classement.recommande() == null) {
            return switch (classement.statut()) {
                case "UN_CANDIDAT" -> "Un seul candidat reste compatible : aucun examen supplémentaire n’est recommandé dans ce modèle.";
                case "AUCUN_CANDIDAT" -> "Aucun candidat ne correspond aux observations : vérifiez le contexte avant de poursuivre.";
                default -> "Aucun indice disponible n’a de gain positif estimable. Une information manquante ne vaut pas un gain nul.";
            };
        }
        var choix = classement.scores().stream()
                .filter(s -> s.indiceId().equals(classement.recommande())).findFirst().orElseThrow();
        var tailles = choix.groupes().values().stream().sorted(Comparator.reverseOrder()).toList();
        int total = tailles.stream().mapToInt(Integer::intValue).sum();
        String repartition = tailles.stream().distinct().count() == 1
                ? tailles.size() + " groupes de " + tailles.getFirst() + (tailles.getFirst() == 1 ? " candidat" : " candidats")
                : tailles.size() + " groupes de tailles " + tailles.stream().map(String::valueOf).collect(Collectors.joining(", "));
        boolean egalite = classement.scores().stream()
                .filter(s -> choix.gainBits().equals(s.gainBits())).count() > 1;
        return "Cet indice sépare les " + total + " candidats en " + repartition
                + ", selon les réponses possibles. Il maximise le gain d’information attendu pour le prochain examen."
                + (egalite ? " Plusieurs indices ont ce gain ; l’identifiant départage l’égalité." : "");
    }
}
