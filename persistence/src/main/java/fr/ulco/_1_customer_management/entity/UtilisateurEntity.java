package fr.ulco._1_customer_management.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "utilisateur")
public class UtilisateurEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    // Mot de passe haché avec BCrypt, jamais stocké en clair
    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    // Compte auquel l'utilisateur est rattaché (null pour un administrateur)
    @Column(name = "compte_id", nullable = true)
    private Long compteId;

    // Constructeur vide obligatoire pour JPA
    public UtilisateurEntity() {
    }

    public UtilisateurEntity(String username, String password, Role role, Long compteId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.compteId = compteId;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Long getCompteId() { return compteId; }
    public void setCompteId(Long compteId) { this.compteId = compteId; }
}
