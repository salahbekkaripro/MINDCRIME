package fr.miage.mindcrime.api.dto.coop;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corps des requêtes de la partie coopérative. */
public final class RequetesCoop {

    private RequetesCoop() {
    }

    public record Joueur(@Size(max = 64) String nom) {
    }

    public record Suspect(@NotBlank @Size(max = 32) String suspect) {
    }

    /** Réponse à la création ou à l'inscription : le jeton identifie le joueur pour la suite. */
    public record Inscription(String code, String role, String jeton) {
    }
}
