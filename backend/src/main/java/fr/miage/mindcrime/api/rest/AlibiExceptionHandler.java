package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.application.interrogatoire.PartieAlibiIntrouvableException;
import fr.miage.mindcrime.application.interrogatoire.PartieAlibiTermineeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = AlibiController.class)
public class AlibiExceptionHandler {

    @ExceptionHandler(PartieAlibiIntrouvableException.class)
    public ResponseEntity<ProblemDetail> introuvable(PartieAlibiIntrouvableException ex) {
        return probleme(HttpStatus.NOT_FOUND, "Partie introuvable", ex.getMessage());
    }

    @ExceptionHandler(PartieAlibiTermineeException.class)
    public ResponseEntity<ProblemDetail> terminee(PartieAlibiTermineeException ex) {
        return probleme(HttpStatus.CONFLICT, "Partie terminee", ex.getMessage());
    }

    private static ResponseEntity<ProblemDetail> probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(statut, detail);
        problem.setTitle(titre);
        return ResponseEntity.status(statut).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
    }
}
