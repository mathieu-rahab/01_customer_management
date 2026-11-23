package fr.ulco._1_customer_management.security;

import fr.ulco._1_customer_management.entity.Role;
import fr.ulco._1_customer_management.entity.UtilisateurEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

// Utilisateur connecté
public class UtilisateurPrincipal implements UserDetails {

    private final String username;
    private final String password;
    private final Role role;
    private final Long compteId;

    public UtilisateurPrincipal(String username, String password, Role role, Long compteId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.compteId = compteId;
    }

    public static UtilisateurPrincipal from(UtilisateurEntity entity) {
        return new UtilisateurPrincipal(entity.getUsername(), entity.getPassword(), entity.getRole(), entity.getCompteId());
    }

    public Role getRole() { return role; }
    public Long getCompteId() { return compteId; }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    // Un administrateur accède à tous les comptes, un utilisateur uniquement au sien
    public boolean peutAccederAuCompte(Long compteId) {
        return isAdmin() || Objects.equals(this.compteId, compteId);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }
}
