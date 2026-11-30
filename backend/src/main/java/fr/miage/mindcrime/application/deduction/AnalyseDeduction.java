package fr.miage.mindcrime.application.deduction;

import fr.miage.mindcrime.moteur.deduction.*;
import java.util.List;

/** Projection publique d'une analyse sur les seules variables et preuves visibles. */
public record AnalyseDeduction(String partieId, long revision, ResultatDeduction.Conclusion conclusion,
        boolean exhaustive, boolean coupableUnique, List<Hypothese> compatibles,
        List<ScenarioAVerifier> nonResolus, List<Elimination> eliminations) {
    static AnalyseDeduction depuis(ResultatDeduction resultat) {
        return new AnalyseDeduction(resultat.contexte().partieId(), resultat.contexte().revision(),
                resultat.conclusion(), resultat.rechercheExhaustive(), resultat.coupableUnique(),
                resultat.scenariosCompatibles(), resultat.scenariosAVerifier(), resultat.eliminations());
    }
}
