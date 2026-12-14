package fr.miage.mindcrime.api.rest;
import fr.miage.mindcrime.application.deduction.investigation.ServiceInvestigation;
import fr.miage.mindcrime.application.port.IdentiteLecteur;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.dao.DataAccessException;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.security.Principal;
import java.util.UUID;
@RestController
@RequestMapping("/api/v1/d5/investigations")
public class InvestigationD5Controller {
    private final ServiceInvestigation service; private final IdentiteLecteur identite;
    public InvestigationD5Controller(ServiceInvestigation service, IdentiteLecteur identite) { this.service=service; this.identite=identite; }
    private UUID lecteur(Principal principal) {
        if (principal == null || !principal.getName().equals(identite.nom())) throw new ServiceInvestigation.Introuvable();
        return identite.acteurId();
    }
    @PostMapping ResponseEntity<ServiceInvestigation.Etat> creer(Principal p) {
        var e=service.creer(lecteur(p));
        return ResponseEntity.created(URI.create("/api/v1/d5/investigations/"+e.id())).cacheControl(CacheControl.noStore()).body(e);
    }
    @GetMapping("/{id}") ResponseEntity<ServiceInvestigation.Etat> lire(@PathVariable UUID id, Principal p) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.consulter(id,lecteur(p)));
    }
    @PostMapping("/{id}/recommandations") ResponseEntity<?> recommander(@PathVariable UUID id,Principal p) {
        return ResponseEntity.status(201).cacheControl(CacheControl.noStore())
                .body(PresentationRecommandationD5.depuis(service.recommander(id,lecteur(p))));
    }
    @GetMapping("/{id}/recommandations") ResponseEntity<?> derniere(@PathVariable UUID id,Principal p) {
        var c=service.derniere(id,lecteur(p));
        return c.isPresent() ? ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(PresentationRecommandationD5.depuis(c.get()))
                : ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
    @PostMapping("/{id}/indices/{indiceId}/examens") ResponseEntity<?> examiner(@PathVariable UUID id,@PathVariable String indiceId,Principal p) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.examiner(id,lecteur(p),indiceId));
    }
}
@RestControllerAdvice(assignableTypes=InvestigationD5Controller.class)
class ErreursInvestigationD5 {
    @ExceptionHandler(ServiceInvestigation.Introuvable.class) ResponseEntity<ProblemDetail> absent() { return erreur(404,"Investigation ou indice inaccessible."); }
    @ExceptionHandler(ServiceInvestigation.ContexteInvalide.class) ResponseEntity<ProblemDetail> conflit() { return erreur(409,"Ce contexte ne permet pas de recommandation fiable."); }
    @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<ProblemDetail> invalide() { return erreur(400,"Requête invalide."); }
    @ExceptionHandler({DataAccessException.class,IllegalStateException.class}) ResponseEntity<ProblemDetail> indisponible() { return erreur(503,"Le stockage est momentanément indisponible."); }
    private ResponseEntity<ProblemDetail> erreur(int code,String message) {
        return ResponseEntity.status(code).cacheControl(CacheControl.noStore()).body(ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(code),message));
    }
}
