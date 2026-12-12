package fr.miage.mindcrime.api.rest.chronologies;

import fr.miage.mindcrime.api.dto.chronologies.AccusationChronometreeDto;
import fr.miage.mindcrime.api.dto.chronologies.AffaireChronometreeDto;
import fr.miage.mindcrime.api.dto.chronologies.VerificationDeplacementDto;
import fr.miage.mindcrime.api.dto.chronologies.VerificationEmploiDuTempsDto;
import fr.miage.mindcrime.api.dto.chronologies.VerifierEmploiDuTempsRequest;
import fr.miage.mindcrime.application.chronologies.AffaireChronometreeUseCase;
import fr.miage.mindcrime.application.chronologies.ConsulterReseauUseCase;
import fr.miage.mindcrime.application.chronologies.EmploiDuTempsVerifie;
import fr.miage.mindcrime.application.chronologies.VerifierEmploiDuTempsUseCase;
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

/** API de D3-B : emplois du temps complets et affaire chronométrée autonome. */
@RestController
@RequestMapping("/api/v1")
public class EmploisDuTempsController {

    private final VerifierEmploiDuTempsUseCase verifier;
    private final AffaireChronometreeUseCase affaires;
    private final ConsulterReseauUseCase reseaux;

    public EmploisDuTempsController(VerifierEmploiDuTempsUseCase verifier, AffaireChronometreeUseCase affaires,
                                    ConsulterReseauUseCase reseaux) {
        this.verifier = verifier;
        this.affaires = affaires;
        this.reseaux = reseaux;
    }

    @GetMapping("/affaires-chronometrees/{affaireId}")
    public AffaireChronometreeDto affaire(@PathVariable String affaireId) {
        return AffaireChronometreeDto.depuisDomaine(affaires.consulter(affaireId));
    }

    @PostMapping("/parties/{partieId}/emplois-du-temps/verifications")
    public ResponseEntity<VerificationEmploiDuTempsDto> verifier(
            @PathVariable String partieId,
            @Valid @RequestBody VerifierEmploiDuTempsRequest requete
    ) {
        EmploiDuTempsVerifie v = verifier.executer(partieId, requete.reseauId(), requete.suspectNormalise(),
                requete.versDomaine());
        ReseauLieux reseau = reseaux.executer(v.reseauId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VerificationEmploiDuTempsDto.depuisDomaine(v, VerificationDeplacementDto.nomsDepuis(reseau)));
    }

    @GetMapping("/parties/{partieId}/emplois-du-temps/verifications")
    public List<VerificationEmploiDuTempsDto> historique(@PathVariable String partieId) {
        Map<String, ReseauLieux> cache = new HashMap<>();
        return verifier.historique(partieId).stream()
                .map(v -> VerificationEmploiDuTempsDto.depuisDomaine(v, VerificationDeplacementDto.nomsDepuis(
                        cache.computeIfAbsent(v.reseauId(), reseaux::executer))))
                .toList();
    }

    @PostMapping("/parties/{partieId}/affaires-chronometrees/{affaireId}/accusations")
    public ResponseEntity<AccusationChronometreeDto.Reponse> accuser(
            @PathVariable String partieId,
            @PathVariable String affaireId,
            @Valid @RequestBody AccusationChronometreeDto.Requete requete
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(AccusationChronometreeDto.Reponse.depuisDomaine(
                affaires.accuser(partieId, affaireId, requete.suspectCode())));
    }
}
