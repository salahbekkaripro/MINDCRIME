package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.application.deduction.*;
import java.security.Principal;
import java.util.Optional;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/parties/{id}/deduction")
class DeductionController {
    private final Optional<SourcePartieDeduction> source;
    private final ServiceDeduction service;

    DeductionController(Optional<SourcePartieDeduction> source, ServiceDeduction service) {
        this.source = source;
        this.service = service;
    }

    private SourcePartieDeduction.Contexte contexte(String id, Principal principal) {
        var fournisseur = source.orElseThrow(() -> new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "Source des parties à raccorder"));
        var contexte = fournisseur.charger(id, Optional.ofNullable(principal).map(Principal::getName))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partie inaccessible"));
        if (!id.equals(contexte.requete().partieId())) throw new IllegalStateException("Contexte de partie incohérent");
        return contexte;
    }

    @GetMapping
    ResponseEntity<AnalyseDeduction> consulter(@PathVariable String id, Principal principal) {
        var analyse = service.consulter(contexte(id, principal));
        return analyse.map(a -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(a))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build());
    }

    @PostMapping
    ResponseEntity<AnalyseDeduction> analyser(@PathVariable String id, Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.analyser(contexte(id, principal)));
    }
}
