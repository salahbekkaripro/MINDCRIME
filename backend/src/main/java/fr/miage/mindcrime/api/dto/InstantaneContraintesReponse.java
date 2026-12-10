package fr.miage.mindcrime.api.dto;

import fr.miage.mindcrime.moteur.contraintes.InstantaneContraintes;
import java.util.List;
import java.util.UUID;

public record InstantaneContraintesReponse(UUID partieId, String revision, String perimetre, String profilRegles,
                                           List<DeclarationContrainteReponse> declarations) {
    public static InstantaneContraintesReponse depuis(InstantaneContraintes instantane) {
        return new InstantaneContraintesReponse(instantane.partieId(), instantane.revision(), instantane.perimetre(),
                instantane.profilRegles(), instantane.declarations().stream().map(DeclarationContrainteReponse::depuis).toList());
    }
}
