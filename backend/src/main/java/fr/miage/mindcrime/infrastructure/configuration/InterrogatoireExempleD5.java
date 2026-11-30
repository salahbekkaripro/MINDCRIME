package fr.miage.mindcrime.infrastructure.configuration;

import fr.miage.mindcrime.application.deduction.AnalyseDeduction;
import fr.miage.mindcrime.application.deduction.ServiceDeduction;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Trois vues prédéfinies d'une seule partie publique fictive. */
@RestController
@Profile({"demo", "d5-exemple"})
class InterrogatoireExempleD5 {
    private final ServiceDeduction service;

    InterrogatoireExempleD5(ServiceDeduction service) { this.service = service; }

    @PostMapping("/api/exemples/d5/interrogatoire/{etape}")
    AnalyseDeduction simuler(@PathVariable String etape) {
        String id = "exemple-interrogatoire";
        var vue = switch (etape) {
            case "avant" -> PartiesExempleD5.exemple(id, 1, "exemple-j1", false, true);
            case "apres" -> PartiesExempleD5.exemple(id, 2, "exemple-j1", true, true);
            case "autre-joueur" -> PartiesExempleD5.exemple(id, 2, "exemple-j2", false, true);
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        return service.analyser(vue);
    }
}
