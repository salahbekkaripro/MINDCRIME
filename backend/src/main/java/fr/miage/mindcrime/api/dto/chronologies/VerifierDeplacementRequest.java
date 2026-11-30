package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.moteur.chronologies.DeplacementDeclare;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

/** Déplacement saisi par le joueur. Les heures sont au format HH:mm, le même jour. */
public record VerifierDeplacementRequest(
        @NotBlank @Size(max = 64) String reseauId,
        @Size(max = 128) String suspect,
        @NotBlank @Size(max = 32) String lieuDepart,
        @NotBlank @Pattern(regexp = HEURE, message = "doit etre au format HH:mm") String heureDepart,
        @NotBlank @Size(max = 32) String lieuArrivee,
        @NotBlank @Pattern(regexp = HEURE, message = "doit etre au format HH:mm") String heureArrivee
) {

    private static final String HEURE = "^([01]\\d|2[0-3]):[0-5]\\d$";

    public DeplacementDeclare versDomaine() {
        return new DeplacementDeclare(lieuDepart, LocalTime.parse(heureDepart), lieuArrivee, LocalTime.parse(heureArrivee));
    }

    /** Suspect normalisé : {@code null} si absent ou vide. */
    public String suspectNormalise() {
        return suspect == null || suspect.isBlank() ? null : suspect.strip();
    }
}
