package fr.miage.mindcrime.application.coop;

import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Contrôle qu'une affaire coopérative exige vraiment la coopération : avec toutes les pièces révélées,
 * les pièces de Holmes seules laissent au moins deux suspects, celles de Watson aussi, et leur mise en
 * commun (intersection) n'en laisse qu'un, le coupable.
 */
public class VerificateurRepartition {

    public record Resultat(boolean valide, Set<String> possiblesHolmes, Set<String> possiblesWatson, String motif) {
    }

    private final AnalyseHolmes holmes;
    private final AnalyseWatson watson;

    public VerificateurRepartition(AnalyseHolmes holmes, AnalyseWatson watson) {
        this.holmes = holmes;
        this.watson = watson;
    }

    public Resultat verifier(AffaireCooperative affaire, ReseauLieux reseau, String coupable) {
        Set<String> h = possibles(holmes.analyser(affaire, reseau, affaire.chapitres()));
        Set<String> w = possibles(watson.analyser(affaire, affaire.chapitres()));
        Set<String> commun = new LinkedHashSet<>(h);
        commun.retainAll(w);
        if (h.size() < 2) {
            return new Resultat(false, h, w, "Holmes peut conclure seul : il ne reste que " + h + ".");
        }
        if (w.size() < 2) {
            return new Resultat(false, h, w, "Watson peut conclure seul : il ne reste que " + w + ".");
        }
        if (!commun.equals(Set.of(coupable))) {
            return new Resultat(false, h, w, "La mise en commun laisse " + commun + " au lieu du seul coupable.");
        }
        return new Resultat(true, h, w, "Chaque role laisse au moins deux suspects ; la mise en commun n'en laisse qu'un.");
    }

    private static Set<String> possibles(List<ConclusionSuspect> conclusions) {
        return conclusions.stream().filter(c -> !c.ecarte()).map(ConclusionSuspect::suspect)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
