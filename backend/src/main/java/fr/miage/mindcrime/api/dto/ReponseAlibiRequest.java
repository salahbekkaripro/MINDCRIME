package fr.miage.mindcrime.api.dto;

import jakarta.validation.constraints.NotBlank;

/** D4-B : le lieu que le joueur annonce en réponse à la question courante du détective. */
public record ReponseAlibiRequest(@NotBlank String lieu) {
}
