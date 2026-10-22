package fr.ulco._1_customer_management.mapper;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.entity.ClientEntity;

public class ClientMapper {

    public static ClientDTO toDTO(ClientEntity entity) {
        if (entity == null) return null;
        ClientDTO dto = new ClientDTO();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setDateDeNaissance(entity.getDateDeNaissance());
        dto.setCodePostal(entity.getCodePostal());
        dto.setVille(entity.getVille());
        dto.setCompteId(entity.getCompteId());
        return dto;
    }

    public static ClientEntity toEntity(ClientDTO dto) {
        if (dto == null) return null;
        ClientEntity entity = new ClientEntity();
        entity.setId(dto.getId());
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setDateDeNaissance(dto.getDateDeNaissance());
        entity.setCodePostal(dto.getCodePostal());
        entity.setVille(dto.getVille());
        entity.setCompteId(dto.getCompteId());
        return entity;
    }

    // Pas d'ID ni de compte : ils ne peuvent pas être fournis à la création
    public static ClientEntity toEntity(CreateClientDTO dto) {
        if (dto == null) return null;
        ClientEntity entity = new ClientEntity();
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setDateDeNaissance(dto.getDateDeNaissance());
        entity.setCodePostal(dto.getCodePostal());
        entity.setVille(dto.getVille());
        return entity;
    }
}