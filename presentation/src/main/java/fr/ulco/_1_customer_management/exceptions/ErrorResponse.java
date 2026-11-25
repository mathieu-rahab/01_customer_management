package fr.ulco._1_customer_management.exceptions;

// Format des erreurs renvoyées par l'API : { "code": "...", "message": "..." }
public record ErrorResponse(String code, String message) {
}
