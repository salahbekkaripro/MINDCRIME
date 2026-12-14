package fr.miage.mindcrime.application.chronologies;

import java.time.LocalDateTime;

/** Accusation persistée d'une affaire chronométrée. */
public record AccusationEnregistree(
        long id,
        String partieId,
        String affaireId,
        String suspectCode,
        boolean correct,
        LocalDateTime creeLe
) {
}
