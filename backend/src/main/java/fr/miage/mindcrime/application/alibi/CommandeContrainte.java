package fr.miage.mindcrime.application.alibi;

import fr.miage.mindcrime.moteur.contraintes.ErreurContratAnalyse;
import fr.miage.mindcrime.moteur.contraintes.NatureContrainte;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Données de saisie ; identité de l'auteur et identifiant de déclaration fournis par le serveur. */
public record CommandeContrainte(UUID suspectConcerneId, Instant instant, NatureContrainte nature,
                                 Set<UUID> lieuIds) {
    public CommandeContrainte {
        if (suspectConcerneId == null || instant == null || nature == null || lieuIds == null
                || lieuIds.stream().anyMatch(Objects::isNull)) {
            throw new ErreurContratAnalyse("Les informations de la contrainte sont obligatoires.");
        }
        lieuIds = Set.copyOf(lieuIds);
    }
}
