package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.application.interrogatoire.SuspectIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class InterrogatoireExceptionHandler {

    @ExceptionHandler(SuspectIntrouvableException.class)
    public ResponseEntity<ProblemDetail> handleSuspectIntrouvable(SuspectIntrouvableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Ressource introuvable");
        problem.setType(URI.create("https://mindcrime.miage.fr/erreurs/ressource-introuvable"));
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
