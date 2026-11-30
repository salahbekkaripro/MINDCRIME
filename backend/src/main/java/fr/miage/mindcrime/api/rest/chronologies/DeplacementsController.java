package fr.miage.mindcrime.api.rest.chronologies;

import fr.miage.mindcrime.api.dto.chronologies.ReseauLieuxDto;
import fr.miage.mindcrime.api.dto.chronologies.VerificationDeplacementDto;
import fr.miage.mindcrime.api.dto.chronologies.VerifierDeplacementRequest;
import fr.miage.mindcrime.application.chronologies.ConsulterReseauUseCase;
import fr.miage.mindcrime.application.chronologies.VerificationEnregistree;
import fr.miage.mindcrime.application.chronologies.VerifierDeplacementUseCase;
import fr.miage.mindcrime.moteur.chronologies.ReseauLieux;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** API du parcours S3 (Alibi / D3-A) : réseau de lieux et vérification de déplacements déclarés. */
@RestController
@RequestMapping("/api/v1")
public class DeplacementsController {

    private final ConsulterReseauUseCase consulterReseau;
    private final VerifierDeplacementUseCase verifierDeplacement;

    public DeplacementsController(ConsulterReseauUseCase consulterReseau, VerifierDeplacementUseCase verifierDeplacement) {
        this.consulterReseau = consulterReseau;
        this.verifierDeplacement = verifierDeplacement;
    }

    @GetMapping("/reseaux/{reseauId}")
    public ReseauLieuxDto consulterReseau(@PathVariable String reseauId) {
        return ReseauLieuxDto.depuisDomaine(consulterReseau.executer(reseauId));
    }

    @PostMapping("/parties/{partieId}/deplacements/verifications")
    public ResponseEntity<VerificationDeplacementDto> verifier(
            @PathVariable String partieId,
            @Valid @RequestBody VerifierDeplacementRequest requete
    ) {
        VerificationEnregistree verification = verifierDeplacement.executer(
                partieId, requete.reseauId(), requete.suspectNormalise(), requete.versDomaine());
        ReseauLieux reseau = consulterReseau.executer(verification.reseauId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VerificationDeplacementDto.depuisDomaine(verification, VerificationDeplacementDto.nomsDepuis(reseau)));
    }

    @GetMapping("/parties/{partieId}/deplacements/verifications")
    public List<VerificationDeplacementDto> historique(@PathVariable String partieId) {
        Map<String, ReseauLieux> reseaux = new HashMap<>();
        return verifierDeplacement.historique(partieId).stream()
                .map(v -> {
                    ReseauLieux reseau = reseaux.computeIfAbsent(v.reseauId(), consulterReseau::executer);
                    return VerificationDeplacementDto.depuisDomaine(v, VerificationDeplacementDto.nomsDepuis(reseau));
                })
                .toList();
    }
}
