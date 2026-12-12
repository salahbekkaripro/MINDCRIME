package fr.miage.mindcrime.api.dto.chronologies;

import fr.miage.mindcrime.application.chronologies.AccusationEnregistree;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Accusation d'une affaire chronométrée : la réponse dit seulement si elle est juste. */
public final class AccusationChronometreeDto {

    private AccusationChronometreeDto() {
    }

    public record Requete(@NotBlank @Size(max = 32) String suspectCode) {
    }

    public record Reponse(long id, String affaireId, String suspectCode, boolean correct, String message) {

        public static Reponse depuisDomaine(AccusationEnregistree a) {
            return new Reponse(a.id(), a.affaireId(), a.suspectCode(), a.correct(), a.correct()
                    ? "Bien vu : cet emploi du temps est physiquement impossible."
                    : "Accusation incorrecte : l'emploi du temps de ce suspect n'est pas prouve impossible.");
        }
    }
}
