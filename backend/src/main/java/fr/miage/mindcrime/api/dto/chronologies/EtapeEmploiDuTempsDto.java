package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.moteur.chronologies.EtapeEmploiDuTemps;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Étape d'emploi du temps en entrée comme en sortie. Heures au format HH:mm. */
public record EtapeEmploiDuTempsDto(
        @NotBlank @Size(max = 32) String lieuId,
        @NotBlank @Pattern(regexp = HEURE, message = "doit etre au format HH:mm") String arriveeAuPlusTot,
        @NotBlank @Pattern(regexp = HEURE, message = "doit etre au format HH:mm") String arriveeAuPlusTard,
        @Min(0) @Max(720) int dureeSurPlaceMinutes
) {

    static final String HEURE = "^([01]\\d|2[0-3]):[0-5]\\d$";
    static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    public EtapeEmploiDuTemps versDomaine() {
        return new EtapeEmploiDuTemps(lieuId, LocalTime.parse(arriveeAuPlusTot), LocalTime.parse(arriveeAuPlusTard),
                dureeSurPlaceMinutes);
    }

    public static EtapeEmploiDuTempsDto depuisDomaine(EtapeEmploiDuTemps e) {
        return new EtapeEmploiDuTempsDto(e.lieuId(), e.arriveeAuPlusTot().format(HH_MM),
                e.arriveeAuPlusTard().format(HH_MM), e.dureeSurPlaceMinutes());
    }
}
