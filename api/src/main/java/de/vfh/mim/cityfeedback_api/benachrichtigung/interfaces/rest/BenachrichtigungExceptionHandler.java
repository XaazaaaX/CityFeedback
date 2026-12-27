package de.vfh.mim.cityfeedback_api.benachrichtigung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.benachrichtigung.application.exception.BenachrichtigungNichtGefundenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Übersetzt Fehler der Benachrichtigungs-Schnittstelle in "Problem Details" (RFC 9457).
 */
@RestControllerAdvice(basePackageClasses = BenachrichtigungController.class)
public class BenachrichtigungExceptionHandler {

    @ExceptionHandler(BenachrichtigungNichtGefundenException.class)
    public ProblemDetail nichtGefunden(BenachrichtigungNichtGefundenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Benachrichtigung nicht gefunden");
        return problem;
    }
}
