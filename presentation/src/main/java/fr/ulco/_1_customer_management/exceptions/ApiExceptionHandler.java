package fr.ulco._1_customer_management.exceptions;

import fr.ulco._1_customer_management.controllers.auth.AuthController;
import fr.ulco._1_customer_management.controllers.customer.ClientController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

// Gestion des erreurs de l'API REST uniquement
@RestControllerAdvice(assignableTypes = {ClientController.class, AuthController.class})
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE", ex.getMessage());
    }

    // Échec d'une validation @Valid : on regroupe les messages de chaque champ
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " : " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return error(HttpStatus.BAD_REQUEST, "PARAMETRES_INVALIDES", message);
    }

    // JSON mal formé ou valeur impossible à convertir (ex : date invalide)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return error(HttpStatus.BAD_REQUEST, "REQUETE_INVALIDE", "Le corps de la requête est invalide ou mal formé");
    }

    // Paramètre d'URL du mauvais type
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, "PARAMETRES_INVALIDES",
                "Le paramètre '" + ex.getName() + "' a une valeur invalide");
    }

    // Login / mot de passe incorrects
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        return error(HttpStatus.UNAUTHORIZED, "IDENTIFIANTS_INVALIDES", "Nom d'utilisateur ou mot de passe incorrect");
    }

    // Droits insuffisants (@PreAuthorize ou client d'un autre compte)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return error(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Vous n'avez pas les droits pour accéder à cette ressource");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleOther(Exception ex) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "ERREUR_INTERNE", "Une erreur interne est survenue");
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(code, message));
    }
}
