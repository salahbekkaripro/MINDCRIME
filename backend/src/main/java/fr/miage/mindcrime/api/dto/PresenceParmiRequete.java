package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.application.alibi.CommandeContrainte;
import fr.miage.mindcrime.moteur.contraintes.DeclarationContrainte;
import fr.miage.mindcrime.moteur.contraintes.ErreurContratAnalyse;
import fr.miage.mindcrime.moteur.contraintes.NatureContrainte;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Ni auteur, ni visibilité, ni identifiant de déclaration ne sont acceptés du client. */
public record PresenceParmiRequete(@NotNull UUID suspectConcerneId, @NotNull Instant instant,
                                   @NotNull @Size(min = 2, max = DeclarationContrainte.LIMITE_LIEUX_PARMI)
                                   List<@NotNull UUID> lieuIds) {
    public CommandeContrainte commande() {
        if (new HashSet<>(lieuIds).size() != lieuIds.size()) {
            throw new ErreurContratAnalyse("Les lieux doivent être distincts.");
        }
        return new CommandeContrainte(suspectConcerneId, instant, NatureContrainte.PRESENCE_PARMI, Set.copyOf(lieuIds));
    }
}
