package fr.miage.mindcrime.api.rest.chronologies;

import fr.miage.mindcrime.application.chronologies.AffaireIntrouvableException;
import fr.miage.mindcrime.application.chronologies.ReseauIntrouvableException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/**
 * Erreurs propres à D3. Les autres erreurs (validation 400, partie introuvable 404, lieu inconnu 400
 * via {@link IllegalArgumentException}) sont traitées par le gestionnaire commun {@code ApiExceptionHandler}.
 */
@RestControllerAdvice(assignableTypes = {DeplacementsController.class, EmploisDuTempsController.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ChronologiesExceptionHandler {

    @ExceptionHandler(ReseauIntrouvableException.class)
    public ResponseEntity<ProblemDetail> reseauIntrouvable(ReseauIntrouvableException ex) {
        return introuvable(ex, "reseau-introuvable");
    }

    @ExceptionHandler(AffaireIntrouvableException.class)
    public ResponseEntity<ProblemDetail> affaireIntrouvable(AffaireIntrouvableException ex) {
        return introuvable(ex, "affaire-introuvable");
    }

    private ResponseEntity<ProblemDetail> introuvable(RuntimeException ex, String code) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Ressource introuvable");
        problem.setType(URI.create("https://mindcrime.miage.fr/erreurs/" + code));
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
