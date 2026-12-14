package fr.miage.mindcrime.api.rest.coop;

import fr.miage.mindcrime.application.coop.ErreursCoop;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/** Erreurs de F3 ; la validation (400) reste traitée par le gestionnaire commun. */
@RestControllerAdvice(assignableTypes = CoopController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CoopExceptionHandler {

    @ExceptionHandler(ErreursCoop.Introuvable.class)
    public ResponseEntity<ProblemDetail> introuvable(ErreursCoop.Introuvable ex) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable", ex.getMessage(), "coop-introuvable");
    }

    @ExceptionHandler(ErreursCoop.EtatInvalide.class)
    public ResponseEntity<ProblemDetail> etat(ErreursCoop.EtatInvalide ex) {
        return probleme(HttpStatus.CONFLICT, "Action impossible", ex.getMessage(), "coop-etat");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetail> jetonAbsent(MissingRequestHeaderException ex) {
        return probleme(HttpStatus.BAD_REQUEST, "Joueur non identifie",
                "L'en-tete " + CoopController.JETON + " est obligatoire.", "coop-jeton");
    }

    private static ResponseEntity<ProblemDetail> probleme(HttpStatus statut, String titre, String detail, String code) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(statut, detail);
        p.setTitle(titre);
        p.setType(URI.create("https://mindcrime.miage.fr/erreurs/" + code));
        return ResponseEntity.status(statut).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(p);
    }
}
