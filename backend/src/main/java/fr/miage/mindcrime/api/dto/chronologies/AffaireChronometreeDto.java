package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.moteur.chronologies.AffaireChronometree;

import java.util.List;

/** Affaire visible par le joueur : les emplois du temps déclarés, jamais la solution. */
public record AffaireChronometreeDto(
        String id,
        String nom,
        String description,
        String reseauId,
        List<SuspectDto> suspects
) {

    public record SuspectDto(String code, String nom, List<EtapeEmploiDuTempsDto> etapes) {
    }

    public static AffaireChronometreeDto depuisDomaine(AffaireChronometree a) {
        return new AffaireChronometreeDto(a.id(), a.nom(), a.description(), a.reseauId(),
                a.suspects().stream().map(s -> new SuspectDto(s.code(), s.nom(),
                        s.emploiDuTemps().etapes().stream().map(EtapeEmploiDuTempsDto::depuisDomaine).toList())).toList());
    }
}
