package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.application.alibi.ContexteInaccessible;
import fr.miage.mindcrime.moteur.contraintes.LimiteAnalyseDepassee;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = {EnqueteJeuController.class, ParcoursR3Controller.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
class ErreursEnqueteJeu {
    @ExceptionHandler({fr.miage.mindcrime.application.enquetecommune.ServiceParcoursR3.Conflit.class,
            fr.miage.mindcrime.application.alibi.RevisionContraintesDepassee.class,
            fr.miage.mindcrime.application.interrogatoire.PartieAlibiTermineeException.class})
    ProblemDetail conflit(RuntimeException e) { return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,e.getMessage()); }
    @ExceptionHandler(fr.miage.mindcrime.application.enqueteur.GenerationEnqueteException.class)
    ProblemDetail generation() { return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY,"La difficulté et le budget demandés ne permettent pas cette génération."); }
    @ExceptionHandler(ContexteInaccessible.class) ProblemDetail absente() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Partie absente ou inaccessible.");
    }
    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail invalide() { return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Vérifiez les informations de la requête."); }
    @ExceptionHandler(LimiteAnalyseDepassee.class) ProblemDetail limite() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, "La limite du dossier est atteinte.");
    }
    @ExceptionHandler({DataAccessException.class, IllegalStateException.class}) ProblemDetail indisponible() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "La partie est momentanément indisponible.");
    }
}
