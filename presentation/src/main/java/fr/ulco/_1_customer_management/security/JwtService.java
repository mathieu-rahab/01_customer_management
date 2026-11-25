package fr.ulco._1_customer_management.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

// Génération et vérification des jetons JWT
@Service
public class JwtService {

    private final SecretKey signInKey;
    private final long jwtExpiration;

    public JwtService(@Value("${security.jwt.secret-key}") String secretKey,
                      @Value("${security.jwt.expiration-time}") long jwtExpiration) {
        this.signInKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
        this.jwtExpiration = jwtExpiration;
    }

    public long getExpirationTime() {
        return jwtExpiration;
    }

    public String generateToken(UtilisateurPrincipal utilisateur) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", utilisateur.getRole().name());
        if (utilisateur.getCompteId() != null) {
            claims.put("compteId", utilisateur.getCompteId());
        }
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(claims)
                .subject(utilisateur.getUsername())
                .issuedAt(new Date(now))
                .expiration(new Date(now + jwtExpiration))
                .signWith(signInKey, Jwts.SIG.HS256)
                .compact();
    }

    // Vérifie la signature et l'expiration, puis retourne le nom d'utilisateur
    // Lève une JwtException si le jeton est invalide, modifié ou expiré
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signInKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
