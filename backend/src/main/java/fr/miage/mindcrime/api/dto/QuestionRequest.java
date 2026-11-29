package fr.miage.mindcrime.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** « Où étiez-vous à {instant} ? » posée à {suspectId}, avec les preuves déjà révélées au joueur. */
public record QuestionRequest(
        @NotBlank String suspectId,
        @NotNull Integer instant,
        List<String> preuvesRevelees
) {
}
