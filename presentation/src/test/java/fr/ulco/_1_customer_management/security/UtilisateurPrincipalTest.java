package fr.ulco._1_customer_management.security;

import fr.ulco._1_customer_management.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import static org.junit.jupiter.api.Assertions.*;

class UtilisateurPrincipalTest {

    private final UtilisateurPrincipal admin = new UtilisateurPrincipal("admin", "hash", Role.ADMIN, null);
    private final UtilisateurPrincipal user = new UtilisateurPrincipal("user", "hash", Role.USER, 4L);

    @Test
    void doitDonnerLAutoriteCorrespondantAuRole() {
        assertEquals("ROLE_ADMIN", admin.getAuthorities().iterator().next().getAuthority());
        assertEquals("ROLE_USER", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElseThrow());
    }

    @Test
    void doitAutoriserLAdminSurTousLesComptes() {
        assertTrue(admin.isAdmin());
        assertTrue(admin.peutAccederAuCompte(4L));
        assertTrue(admin.peutAccederAuCompte(7L));
    }

    @Test
    void doitLimiterLUtilisateurASonCompte() {
        assertFalse(user.isAdmin());
        assertTrue(user.peutAccederAuCompte(4L));
        assertFalse(user.peutAccederAuCompte(7L));
        assertFalse(user.peutAccederAuCompte(null));
    }
}
