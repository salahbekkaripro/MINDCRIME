package fr.miage.mindcrime.api.rest;

import fr.miage.mindcrime.application.alibi.ContexteInaccessible;
import fr.miage.mindcrime.application.alibi.RevisionContraintesDepassee;
import fr.miage.mindcrime.moteur.contraintes.ErreurContratAnalyse;
import fr.miage.mindcrime.moteur.contraintes.LimiteAnalyseDepassee;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Gestionnaire limité à D2-B ; les contrats d'erreur R2 et des autres domaines sont préservés. */
@RestControllerAdvice(assignableTypes = ContraintesControleur.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErreursContraintesApi {
    @ExceptionHandler(ContexteInaccessible.class) ProblemDetail inaccessible() {
        return probleme(HttpStatus.NOT_FOUND, "Dossier ou référence inaccessible.");
    }
    @ExceptionHandler({MethodArgumentNotValidException.class, ErreurContratAnalyse.class})
    ProblemDetail invalide() {
        return probleme(HttpStatus.UNPROCESSABLE_ENTITY, "Les informations de contrainte sont invalides ou incomplètes.");
    }
    @ExceptionHandler(LimiteAnalyseDepassee.class) ProblemDetail limite() {
        return probleme(HttpStatus.UNPROCESSABLE_ENTITY, "La limite de déclarations analysables est atteinte. Aucune analyse tronquée n'a été effectuée.");
    }
    @ExceptionHandler(RevisionContraintesDepassee.class) ProblemDetail revision() {
        return probleme(HttpStatus.CONFLICT, "Les déclarations visibles ont changé. Actualisez leur liste avant de demander une explication.");
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail illisible() {
        return probleme(HttpStatus.BAD_REQUEST, "La requête ne respecte pas le format attendu.");
    }
    @ExceptionHandler({DataAccessException.class, TransactionException.class}) ProblemDetail stockage() {
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Le stockage est temporairement indisponible. Réessayez plus tard.");
    }
    private ProblemDetail probleme(HttpStatus statut, String detail) {
        return ProblemDetail.forStatusAndDetail(statut, detail);
    }
}
