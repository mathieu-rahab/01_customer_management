package fr.ulco._1_customer_management.service;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Service réel injecté par Spring + vraie base H2 (couches business et persistence)
@SpringBootTest
@Transactional
class ClientServiceIT {

    @Autowired
    private ClientService clientService;

    private static CreateClientDTO unNouveauClient() {
        CreateClientDTO dto = new CreateClientDTO();
        dto.setNom("Dupont");
        dto.setPrenom("Jean");
        dto.setDateDeNaissance(LocalDate.of(1990, 5, 1));
        dto.setCodePostal("59000");
        dto.setVille("Lille");
        return dto;
    }

    @Test
    void doitAjouterEtRecupererUnClient() {
        ClientDTO created = clientService.create(unNouveauClient(), ClientService.COMPTE_PAR_DEFAUT);

        Optional<ClientDTO> found = clientService.findById(created.getId());

        assertTrue(found.isPresent());
        assertEquals("Dupont", found.get().getNom());
        assertEquals(4L, found.get().getCompteId());
    }

    @Test
    void doitRetrouverLeClientCreeDansSonCompte() {
        ClientDTO created = clientService.create(unNouveauClient(), ClientService.COMPTE_PAR_DEFAUT);

        assertTrue(clientService.findByCompteId(4L).stream()
                .anyMatch(c -> c.getId().equals(created.getId())));
    }

    @Test
    void doitModifierUnClient() {
        ClientDTO created = clientService.create(unNouveauClient(), ClientService.COMPTE_PAR_DEFAUT);
        created.setVille("Arras");

        clientService.update(created.getId(), created);

        assertEquals("Arras", clientService.findById(created.getId()).orElseThrow().getVille());
    }

    @Test
    void doitSupprimerUnClient() {
        ClientDTO created = clientService.create(unNouveauClient(), ClientService.COMPTE_PAR_DEFAUT);

        assertTrue(clientService.delete(created.getId()));
        assertTrue(clientService.findById(created.getId()).isEmpty());
    }
}
