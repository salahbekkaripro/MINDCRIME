package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.api.dto.*;
import fr.miage.mindcrime.api.dto.chronologies.VerificationDeplacementDto;
import fr.miage.mindcrime.application.enquetecommune.ServicePartieLiee;
import fr.miage.mindcrime.application.deduction.AnalyseDeduction;
import fr.miage.mindcrime.application.port.IdentiteLecteur;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/enquetes-jeu")
public class EnqueteJeuController {
    private final ServicePartieLiee service;
    private final IdentiteLecteur lecteur;
    public EnqueteJeuController(ServicePartieLiee service, IdentiteLecteur lecteur) {
        this.service = service; this.lecteur = lecteur;
    }
    public record Question(@NotBlank String suspectId, @Min(1200) @Max(1320) int instant) { }
    public record Deplacement(@NotBlank String suspectId, @NotBlank String lieuDepart,
            @NotBlank @Pattern(regexp="([01][0-9]|2[0-3]):[0-5][0-9]") String heureDepart,
            @NotBlank String lieuArrivee,
            @NotBlank @Pattern(regexp="([01][0-9]|2[0-3]):[0-5][0-9]") String heureArrivee) { }
    @PostMapping public ResponseEntity<EtatEnqueteJeu> creer(@Valid @RequestBody GenererEnqueteRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(EtatEnqueteJeu.depuis(service.creer(lecteur, r.seedOuDefaut(), r.nombreSuspectsOuDefaut())));
    }
    @GetMapping("/{id}") public ResponseEntity<EtatEnqueteJeu> consulter(@PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(EtatEnqueteJeu.depuis(service.consulter(id, lecteur.acteurId())));
    }
    @PostMapping("/{id}/questions") public EtatEnqueteJeu interroger(@PathVariable UUID id, @Valid @RequestBody Question r) {
        return EtatEnqueteJeu.depuis(service.interroger(id, lecteur.acteurId(), r.suspectId(), r.instant()));
    }
    @GetMapping("/{id}/deduction") public ResponseEntity<AnalyseDeduction> lireDeduction(@PathVariable UUID id) {
        return service.consulter(id, lecteur.acteurId()).deduction()
                .map(a -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(a))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build());
    }
    @PostMapping("/{id}/deduction") public AnalyseDeduction analyser(@PathVariable UUID id) {
        return service.analyser(id, lecteur.acteurId());
    }
    @PostMapping("/{id}/deplacements") public VerificationDeplacementDto deplacement(@PathVariable UUID id, @Valid @RequestBody Deplacement r) {
        var resultat = service.deplacement(id, lecteur.acteurId(), r.suspectId(), r.lieuDepart(), r.lieuArrivee(),
                LocalTime.parse(r.heureDepart()), LocalTime.parse(r.heureArrivee()));
        return VerificationDeplacementDto.depuisDomaine(resultat, code -> code);
    }
}
