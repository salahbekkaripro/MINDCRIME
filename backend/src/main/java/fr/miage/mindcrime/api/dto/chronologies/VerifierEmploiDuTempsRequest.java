package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.moteur.chronologies.EmploiDuTemps;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Emploi du temps saisi ou repris d'une affaire, à vérifier sur un réseau. */
public record VerifierEmploiDuTempsRequest(
        @NotBlank @Size(max = 64) String reseauId,
        @Size(max = 128) String suspect,
        @NotNull @Size(min = 1, max = EmploiDuTemps.ETAPES_MAX) List<@Valid @NotNull EtapeEmploiDuTempsDto> etapes
) {

    public EmploiDuTemps versDomaine() {
        return new EmploiDuTemps(etapes.stream().map(EtapeEmploiDuTempsDto::versDomaine).toList());
    }

    public String suspectNormalise() {
        return suspect == null || suspect.isBlank() ? null : suspect.strip();
    }
}
