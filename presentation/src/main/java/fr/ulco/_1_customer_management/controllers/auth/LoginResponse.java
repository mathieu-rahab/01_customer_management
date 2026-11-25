package fr.ulco._1_customer_management.controllers.auth;

// expiresIn : durée de validité du jeton en millisecondes
public record LoginResponse(String token, String type, long expiresIn, String role, Long compteId) {
}
