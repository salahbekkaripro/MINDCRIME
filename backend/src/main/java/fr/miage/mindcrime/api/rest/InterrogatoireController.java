package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.api.dto.DeclarationDto;
import fr.miage.mindcrime.api.dto.QuestionRequest;
import fr.miage.mindcrime.api.dto.ScenarioVisibleDto;
import fr.miage.mindcrime.application.interrogatoire.DeclarationEnregistree;
import fr.miage.mindcrime.application.interrogatoire.InterrogerSuspectUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class InterrogatoireController {

    private final InterrogerSuspectUseCase interrogerSuspectUseCase;

    public InterrogatoireController(InterrogerSuspectUseCase interrogerSuspectUseCase) {
        this.interrogerSuspectUseCase = interrogerSuspectUseCase;
    }

    @GetMapping("/interrogatoires/scenario")
    public ScenarioVisibleDto scenario() {
        return ScenarioVisibleDto.depuisDomaine(interrogerSuspectUseCase.scenario());
    }

    @PostMapping("/parties/{partieId}/interrogatoires")
    public ResponseEntity<DeclarationDto> poserQuestion(
            @PathVariable String partieId,
            @Valid @RequestBody QuestionRequest request
    ) {
        DeclarationEnregistree declaration = interrogerSuspectUseCase.executer(
                partieId, request.suspectId(), request.instant(), request.preuvesRevelees());
        return ResponseEntity.status(HttpStatus.CREATED).body(DeclarationDto.depuisDomaine(declaration));
    }

    @GetMapping("/parties/{partieId}/interrogatoires")
    public List<DeclarationDto> declarations(@PathVariable String partieId) {
        return interrogerSuspectUseCase.declarations(partieId).stream()
                .map(DeclarationDto::depuisDomaine)
                .toList();
    }
}
