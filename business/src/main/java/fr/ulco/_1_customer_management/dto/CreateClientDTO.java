package fr.ulco._1_customer_management.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class CreateClientDTO {
    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 30, message = "Le nom ne doit pas dépasser 30 caractères")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 30, message = "Le prénom ne doit pas dépasser 30 caractères")
    private String prenom;

    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateDeNaissance;

    @NotBlank(message = "Le code postal est obligatoire")
    @Pattern(regexp = "^$|^\\d{5}$", message = "Le code postal doit contenir 5 chiffres")
    private String codePostal;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 40, message = "La ville ne doit pas dépasser 40 caractères")
    private String ville;

    public CreateClientDTO() {
    }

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
}
