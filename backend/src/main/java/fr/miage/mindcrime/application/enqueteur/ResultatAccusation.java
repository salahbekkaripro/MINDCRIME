package fr.miage.mindcrime.application.enqueteur;

public record ResultatAccusation(
        String enqueteId,
        String suspectAccuseId,
        String suspectAccuseNom,
        boolean correct,
        String message
) {
}