package fr.miage.mindcrime.api.rest.coop;

import fr.miage.mindcrime.api.dto.coop.EtatCoopDto;
import fr.miage.mindcrime.api.dto.coop.RequetesCoop;
import fr.miage.mindcrime.application.coop.PartieCoop;
import fr.miage.mindcrime.application.coop.PartieCoopUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API de F3 : enquête à deux. Le joueur est identifié par le jeton reçu à l'inscription, transmis dans
 * l'en-tête {@value #JETON} ; la vue renvoyée ne contient que les pièces de son rôle.
 */
@RestController
@RequestMapping("/api/v1/coop/parties")
public class CoopController {

    static final String JETON = "X-Joueur-Coop";

    private final PartieCoopUseCase coop;

    public CoopController(PartieCoopUseCase coop) {
        this.coop = coop;
    }

    @org.springframework.web.bind.annotation.ModelAttribute
    void cachePrive(jakarta.servlet.http.HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }

    @PostMapping
    public ResponseEntity<RequetesCoop.Inscription> creer(@Valid @RequestBody(required = false) RequetesCoop.Joueur r) {
        return inscription(coop.creer(r == null ? null : r.nom()));
    }

    @PostMapping("/{code}/joueurs")
    public ResponseEntity<RequetesCoop.Inscription> rejoindre(@PathVariable String code,
                                                              @Valid @RequestBody(required = false) RequetesCoop.Joueur r) {
        return inscription(coop.rejoindre(code.toUpperCase(), r == null ? null : r.nom()));
    }

    @GetMapping("/moi")
    public EtatCoopDto etat(@RequestHeader(JETON) String jeton) {
        return EtatCoopDto.depuis(coop.vue(jeton));
    }

    @PostMapping("/moi/chapitre-suivant")
    public EtatCoopDto chapitreSuivant(@RequestHeader(JETON) String jeton,
            @RequestHeader(value = "X-Chapitre", required = false) Integer chapitre) {
        return EtatCoopDto.depuis(coop.chapitreSuivant(jeton, chapitre));
    }

    @PostMapping("/moi/appels")
    public ResponseEntity<EtatCoopDto> appeler(@RequestHeader(JETON) String jeton,
            @RequestHeader(value = "X-Chapitre", required = false) Integer chapitre,
            @RequestHeader(value = "X-Appels-Restants", required = false) Integer appels,
                                               @Valid @RequestBody RequetesCoop.Suspect r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(EtatCoopDto.depuis(coop.appeler(jeton, r.suspect(), chapitre, appels)));
    }

    @PostMapping("/moi/accusations")
    public EtatCoopDto accuser(@RequestHeader(JETON) String jeton, @Valid @RequestBody RequetesCoop.Suspect r) {
        return EtatCoopDto.depuis(coop.accuser(jeton, r.suspect()));
    }

    private static ResponseEntity<RequetesCoop.Inscription> inscription(PartieCoop.Joueur j) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RequetesCoop.Inscription(j.code(), j.role().name(), j.jeton()));
    }
}
