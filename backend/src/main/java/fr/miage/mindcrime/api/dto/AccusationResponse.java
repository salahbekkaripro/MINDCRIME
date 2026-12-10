package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.application.enqueteur.ResultatAccusation;

public record AccusationResponse(
        String enqueteId,
        String suspectAccuseId,
        String suspectAccuseNom,
        boolean correct,
        String message
) {
    public static AccusationResponse depuisResultat(ResultatAccusation resultat) {
        return new AccusationResponse(
                resultat.enqueteId(),
                resultat.suspectAccuseId(),
                resultat.suspectAccuseNom(),
                resultat.correct(),
                resultat.message()
        );
    }
}