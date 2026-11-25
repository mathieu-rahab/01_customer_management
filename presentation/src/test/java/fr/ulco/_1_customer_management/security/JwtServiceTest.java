package fr.ulco._1_customer_management.security;

import fr.ulco._1_customer_management.entity.Role;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // Clés de test (Base64, 256 bits)
    private static final String CLE = "dGVzdC1rZXktdGVzdC1rZXktdGVzdC1rZXktdGVzdC0=";
    private static final String AUTRE_CLE = "YXV0cmUtY2xlLWF1dHJlLWNsZS1hdXRyZS1jbGUtYXU=";

    private JwtService jwtService;
    private UtilisateurPrincipal utilisateur;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(CLE, 60_000);
        utilisateur = new UtilisateurPrincipal("user", "hash", Role.USER, 4L);
    }

    @Test
    void doitGenererUnJetonContenantLeNomDUtilisateur() {
        String token = jwtService.generateToken(utilisateur);

        assertEquals(3, token.split("\\.").length); // header.payload.signature
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("user", jwtService.extractUsername(token));
    }

    @Test
    void doitRefuserUnJetonModifie() {
        String token = jwtService.generateToken(utilisateur);
        // On remplace la signature : le jeton n'est plus authentique
        String modifie = token.substring(0, token.lastIndexOf('.') + 1) + "signatureInvalide";

        assertFalse(jwtService.isTokenValid(modifie));
        assertThrows(JwtException.class, () -> jwtService.extractUsername(modifie));
    }

    @Test
    void doitRefuserUnJetonSigneAvecUneAutreCle() {
        String token = new JwtService(AUTRE_CLE, 60_000).generateToken(utilisateur);

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void doitRefuserUnJetonExpire() {
        JwtService serviceExpire = new JwtService(CLE, -1_000); // jeton déjà expiré à sa création
        String token = serviceExpire.generateToken(utilisateur);

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void doitRefuserUnJetonMalForme() {
        assertFalse(jwtService.isTokenValid("pas-un-jwt"));
        assertFalse(jwtService.isTokenValid(""));
    }
}
