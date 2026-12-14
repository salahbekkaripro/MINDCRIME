package fr.miage.mindcrime.api.dto;

import jakarta.validation.constraints.NotBlank;

public record AccuserSuspectRequest(
        @NotBlank(message = "suspectId est obligatoire")
        String suspectId
) {
}