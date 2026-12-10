package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.application.interrogatoire.PartieAlibi;
import fr.miage.mindcrime.moteur.interrogatoire.ScenarioInterrogatoire;

import java.util.List;

/**
 * D4-B : vue d'une partie Alibi. Les preuves du détective ne sont jamais envoyées :
 * le joueur ne découvre une preuve que lorsqu'elle le démasque (dans {@code verdict}).
 */
public record PartieAlibiDto(
        String partieId,
        String statut,
        int questionsRestantes,
        Integer questionInstant,
        String questionLibelle,
        int probabiliteDemasquerPourcent,
        List<ReponseDto> reponses,
        String verdict
) {
    public record ReponseDto(int instant, String instantLibelle, String lieuId) {
    }

    public static PartieAlibiDto depuisDomaine(PartieAlibi partie) {
        Integer instant = partie.questionCourante();
        return new PartieAlibiDto(
                partie.id(),
                partie.statut().name(),
                partie.questionsRestantes(),
                instant,
                instant == null ? null : ScenarioInterrogatoire.libelle(instant),
                (int) Math.round(partie.probabiliteDemasquer() * 100),
                partie.reponses().stream()
                        .map(f -> new ReponseDto(f.instant(), ScenarioInterrogatoire.libelle(f.instant()), f.lieu()))
                        .toList(),
                partie.verdict());
    }
}
