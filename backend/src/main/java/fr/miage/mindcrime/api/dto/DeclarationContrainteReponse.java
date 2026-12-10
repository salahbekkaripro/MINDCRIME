package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.moteur.contraintes.DeclarationContrainte;
import fr.miage.mindcrime.moteur.contraintes.NatureContrainte;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Une déclaration entière, même si elle cite plusieurs lieux ; références conservées sans regroupement. */
public record DeclarationContrainteReponse(UUID id, UUID partieId, UUID auteurId, UUID suspectConcerneId,
                                           Instant instant, NatureContrainte nature, List<UUID> lieuIds) {
    public static DeclarationContrainteReponse depuis(DeclarationContrainte declaration) {
        return new DeclarationContrainteReponse(declaration.id(), declaration.partieId(), declaration.auteurId(),
                declaration.suspectConcerneId(), declaration.instant(), declaration.nature(),
                declaration.lieuIds().stream().sorted(Comparator.comparing(UUID::toString)).toList());
    }
}
