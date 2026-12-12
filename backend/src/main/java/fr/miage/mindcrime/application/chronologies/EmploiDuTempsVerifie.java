package fr.miage.mindcrime.application.chronologies;

import fr.miage.mindcrime.moteur.chronologies.VerificationEmploiDuTemps;

import java.time.LocalDateTime;

/** Vérification d'emploi du temps persistée. {@code suspect} est un libellé libre, éventuellement {@code null}. */
public record EmploiDuTempsVerifie(
        long id,
        String partieId,
        String reseauId,
        String suspect,
        VerificationEmploiDuTemps resultat,
        LocalDateTime creeLe
) {
}
