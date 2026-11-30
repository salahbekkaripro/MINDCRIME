package fr.miage.mindcrime.api.rest;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/** Les erreurs techniques ne constituent jamais une élimination et n'exposent pas les données internes. */
@RestControllerAdvice(assignableTypes = {DeductionController.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
class DeductionExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ProblemDetail> ressource(ResponseStatusException erreur) {
        var problem = ProblemDetail.forStatusAndDetail(erreur.getStatusCode(),
                erreur.getReason() == null ? "Ressource indisponible" : erreur.getReason());
        return ResponseEntity.status(erreur.getStatusCode())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
    }

    @ExceptionHandler({IllegalStateException.class, DataAccessException.class})
    ResponseEntity<ProblemDetail> analyseIndisponible(RuntimeException erreur) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "L'analyse est momentanément indisponible.");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
    }
}
