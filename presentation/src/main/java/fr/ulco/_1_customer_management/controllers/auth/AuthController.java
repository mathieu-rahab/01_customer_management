package fr.ulco._1_customer_management.controllers.auth;

import fr.ulco._1_customer_management.security.JwtService;
import fr.ulco._1_customer_management.security.UtilisateurPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Obtention d'un jeton JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @SecurityRequirements // route publique
    @Operation(summary = "Se connecter et récupérer un jeton JWT")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        // Vérifie login / mot de passe (BCrypt) ; lève BadCredentialsException sinon
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UtilisateurPrincipal utilisateur = (UtilisateurPrincipal) authentication.getPrincipal();

        return new LoginResponse(
                jwtService.generateToken(utilisateur),
                "Bearer",
                jwtService.getExpirationTime(),
                utilisateur.getRole().name(),
                utilisateur.getCompteId());
    }
}
