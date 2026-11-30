package fr.miage.mindcrime.application.chronologies;

import fr.miage.mindcrime.moteur.chronologies.DeplacementDeclare;
import fr.miage.mindcrime.moteur.chronologies.VerificationDeplacement;

import java.time.LocalDateTime;

/**
 * Vérification persistée : la déclaration saisie et le résultat calculé au moment de la saisie.
 *
 * @param suspect libellé libre du suspect concerné, ou {@code null}
 */
public record VerificationEnregistree(
        long id,
        String partieId,
        String reseauId,
        String suspect,
        DeplacementDeclare deplacement,
        VerificationDeplacement resultat,
        LocalDateTime creeLe
) {
}
