package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;
import fr.miage.mindcrime.moteur.interrogatoire.SuspectInterroge;

import java.util.List;

/**
 * D4-B : ce que le joueur sait en incarnant le coupable : son nom, le plan, le crime
 * et son propre emploi du temps réel. Les preuves du détective restent cachées.
 */
public record ScenarioAlibiDto(
        String suspectNom,
        List<String> lieux,
        String lieuCrime,
        String instantCrimeLibelle,
        int nombreQuestions,
        List<MomentDto> emploiDuTemps
) {
    public record MomentDto(int instant, String instantLibelle, String lieuId) {
    }

    public static ScenarioAlibiDto depuisDomaine(ScenarioInterrogatoire scenario, SuspectInterroge suspect,
                                                 int nombreQuestions) {
        return new ScenarioAlibiDto(
                suspect.nom(),
                scenario.plan().lieux(),
                scenario.lieuCrime(),
                ScenarioInterrogatoire.libelle(scenario.instantCrime()),
                nombreQuestions,
                scenario.instants().stream().sorted()
                        .map(t -> new MomentDto(t, ScenarioInterrogatoire.libelle(t), suspect.lieuA(t)))
                        .toList());
    }
}
