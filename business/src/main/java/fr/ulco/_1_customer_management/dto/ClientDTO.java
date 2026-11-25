package fr.ulco._1_customer_management.dto;

import java.time.LocalDate;

public class ClientDTO {
    private Long id;
    private String nom;
    private String prenom;
    private LocalDate dateDeNaissance;
    private String codePostal;
    private String ville;
    private Long compteId;

    public ClientDTO() {
    }

    // Générez ici tous les Getters et Setters (comme dans ClientEntity)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public LocalDate getDateDeNaissance() { return dateDeNaissance; }
    public void setDateDeNaissance(LocalDate dateDeNaissance) { this.dateDeNaissance = dateDeNaissance; }
    public String getCodePostal() { return codePostal; }
    public void setCodePostal(String codePostal) { this.codePostal = codePostal; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public Long getCompteId() { return compteId; }
    public void setCompteId(Long compteId) { this.compteId = compteId; }
}