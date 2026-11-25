package fr.ulco._1_customer_management.mapper;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.entity.ClientEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ClientMapperTest {

    @Test
    void doitConvertirUneEntiteEnDTO() {
        ClientEntity entity = new ClientEntity();
        entity.setId(1L);
        entity.setNom("Dupont");
        entity.setPrenom("Jean");
        entity.setDateDeNaissance(LocalDate.of(1990, 5, 1));
        entity.setCodePostal("59000");
        entity.setVille("Lille");
        entity.setCompteId(4L);

        ClientDTO dto = ClientMapper.toDTO(entity);

        assertEquals(1L, dto.getId());
        assertEquals("Dupont", dto.getNom());
        assertEquals("Jean", dto.getPrenom());
        assertEquals(LocalDate.of(1990, 5, 1), dto.getDateDeNaissance());
        assertEquals("59000", dto.getCodePostal());
        assertEquals("Lille", dto.getVille());
        assertEquals(4L, dto.getCompteId());
    }

    @Test
    void doitConvertirUnDTOEnEntite() {
        ClientDTO dto = new ClientDTO();
        dto.setId(2L);
        dto.setNom("Martin");
        dto.setCompteId(7L);

        ClientEntity entity = ClientMapper.toEntity(dto);

        assertEquals(2L, entity.getId());
        assertEquals("Martin", entity.getNom());
        assertEquals(7L, entity.getCompteId());
    }

    @Test
    void doitConvertirUnCreateClientDTOSansIdNiCompte() {
        CreateClientDTO dto = new CreateClientDTO();
        dto.setNom("Martin");
        dto.setPrenom("Paul");
        dto.setDateDeNaissance(LocalDate.of(1985, 2, 3));
        dto.setCodePostal("62000");
        dto.setVille("Arras");

        ClientEntity entity = ClientMapper.toEntity(dto);

        assertNull(entity.getId());
        assertNull(entity.getCompteId());
        assertEquals("Martin", entity.getNom());
        assertEquals("Paul", entity.getPrenom());
        assertEquals(LocalDate.of(1985, 2, 3), entity.getDateDeNaissance());
        assertEquals("62000", entity.getCodePostal());
        assertEquals("Arras", entity.getVille());
    }

    @Test
    void doitRetournerNullPourUneValeurNull() {
        assertNull(ClientMapper.toDTO(null));
        assertNull(ClientMapper.toEntity((ClientDTO) null));
        assertNull(ClientMapper.toEntity((CreateClientDTO) null));
    }
}
