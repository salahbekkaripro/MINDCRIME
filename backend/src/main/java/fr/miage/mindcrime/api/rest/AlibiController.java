package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.api.dto.PartieAlibiDto;
import fr.miage.mindcrime.api.dto.ReponseAlibiRequest;
import fr.miage.mindcrime.api.dto.ScenarioAlibiDto;
import fr.miage.mindcrime.application.interrogatoire.JouerAlibiUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** D4-B : mode Alibi, le joueur incarne le coupable face au détective. */
@RestController
@RequestMapping("/api/v1/alibi")
public class AlibiController {

    private final JouerAlibiUseCase jouerAlibi;
    private final AccesParcoursAutonome acces;

    public AlibiController(JouerAlibiUseCase jouerAlibi,AccesParcoursAutonome acces) {
        this.jouerAlibi = jouerAlibi;
        this.acces=acces;
    }

    @GetMapping("/scenario")
    public ScenarioAlibiDto scenario() {
        return ScenarioAlibiDto.depuisDomaine(jouerAlibi.scenario(), jouerAlibi.suspectIncarne(),
                JouerAlibiUseCase.QUESTIONS_PAR_PARTIE);
    }

    @PostMapping("/parties")
    public ResponseEntity<PartieAlibiDto> demarrer() {
        return ResponseEntity.status(HttpStatus.CREATED).body(PartieAlibiDto.depuisDomaine(jouerAlibi.demarrer()));
    }

    @GetMapping("/parties/{partieId}")
    public PartieAlibiDto consulter(@PathVariable String partieId) {
        acces.verifier(partieId);
        return PartieAlibiDto.depuisDomaine(jouerAlibi.consulter(partieId));
    }

    @PostMapping("/parties/{partieId}/reponses")
    public PartieAlibiDto repondre(@PathVariable String partieId, @Valid @RequestBody ReponseAlibiRequest request) {
        acces.verifier(partieId);
        return PartieAlibiDto.depuisDomaine(jouerAlibi.repondre(partieId, request.lieu()));
    }
}
