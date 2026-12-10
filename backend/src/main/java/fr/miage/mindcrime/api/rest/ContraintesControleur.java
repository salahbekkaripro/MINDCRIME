package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.api.dto.DeclarationContrainteReponse;
import fr.miage.mindcrime.api.dto.DemandeNoyauMinimal;
import fr.miage.mindcrime.api.dto.InstantaneContraintesReponse;
import fr.miage.mindcrime.api.dto.NoyauMinimalReponse;
import fr.miage.mindcrime.api.dto.PresenceParmiRequete;
import fr.miage.mindcrime.application.alibi.ConsulterContraintes;
import fr.miage.mindcrime.application.alibi.ContexteInaccessible;
import fr.miage.mindcrime.application.alibi.ExpliquerContradiction;
import fr.miage.mindcrime.application.alibi.SoumettreContrainte;
import fr.miage.mindcrime.application.port.IdentiteLecteur;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/parties/{partieId}")
public class ContraintesControleur {
    private final ConsulterContraintes consulter;
    private final ExpliquerContradiction expliquer;
    private final SoumettreContrainte soumettre;
    private final IdentiteLecteur identite;

    public ContraintesControleur(ConsulterContraintes consulter, ExpliquerContradiction expliquer,
                                SoumettreContrainte soumettre, IdentiteLecteur identite) {
        this.consulter = consulter;
        this.expliquer = expliquer;
        this.soumettre = soumettre;
        this.identite = identite;
    }

    @GetMapping("/contraintes")
    InstantaneContraintesReponse liste(@PathVariable UUID partieId) {
        return InstantaneContraintesReponse.depuis(consulter.charger(partieId, identite.acteurId()));
    }

    @GetMapping("/contraintes/{declarationId}")
    DeclarationContrainteReponse declaration(@PathVariable UUID partieId, @PathVariable UUID declarationId) {
        return consulter.charger(partieId, identite.acteurId()).declarations().stream()
                .filter(d -> d.id().equals(declarationId)).findFirst().map(DeclarationContrainteReponse::depuis)
                .orElseThrow(ContexteInaccessible::new);
    }

    @PostMapping(value = "/presences-parmi", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DeclarationContrainteReponse> soumettre(@PathVariable UUID partieId,
                                                          @Valid @RequestBody PresenceParmiRequete corps) {
        var declaration = soumettre.executer(partieId, identite.acteurId(), corps.commande());
        return ResponseEntity.created(URI.create("/api/v1/parties/" + partieId + "/contraintes/" + declaration.id()))
                .body(DeclarationContrainteReponse.depuis(declaration));
    }

    @PostMapping(value = "/explications/noyau-minimal", consumes = MediaType.APPLICATION_JSON_VALUE)
    NoyauMinimalReponse expliquer(@PathVariable UUID partieId, @Valid @RequestBody DemandeNoyauMinimal corps) {
        return NoyauMinimalReponse.depuis(expliquer.executer(partieId, identite.acteurId(), corps.revisionAttendue()));
    }
}
