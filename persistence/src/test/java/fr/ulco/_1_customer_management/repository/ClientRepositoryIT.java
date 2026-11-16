package fr.ulco._1_customer_management.repository;

import fr.ulco._1_customer_management.entity.ClientEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Base H2 en mémoire, requêtes SQL, rollback après chaque test
@DataJpaTest
class ClientRepositoryIT {

    @Autowired
    private ClientRepository clientRepository;

    private static ClientEntity unClient(String nom, Long compteId) {
        ClientEntity entity = new ClientEntity();
        entity.setNom(nom);
        entity.setPrenom("Jean");
        entity.setDateDeNaissance(LocalDate.of(1990, 5, 1));
        entity.setCodePostal("59000");
        entity.setVille("Lille");
        entity.setCompteId(compteId);
        return entity;
    }

    @Test
    void doitEnregistrerEtRetrouverUnClient() {
        ClientEntity saved = clientRepository.save(unClient("Dupont", 4L));

        Optional<ClientEntity> found = clientRepository.findById(saved.getId());

        assertNotNull(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Dupont", found.get().getNom());
        assertEquals(LocalDate.of(1990, 5, 1), found.get().getDateDeNaissance());
    }

    @Test
    void doitTrouverLesClientsDUnCompte() {
        clientRepository.save(unClient("Dupont", 4L));
        clientRepository.save(unClient("Martin", 4L));
        clientRepository.save(unClient("Durand", 7L));

        List<ClientEntity> result = clientRepository.findByCompteId(4L);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(c -> c.getCompteId() == 4L));
    }

    @Test
    void doitRetournerUneListeVidePourUnCompteSansClient() {
        clientRepository.save(unClient("Dupont", 4L));

        assertTrue(clientRepository.findByCompteId(999L).isEmpty());
    }

    @Test
    void doitSupprimerUnClient() {
        ClientEntity saved = clientRepository.save(unClient("Dupont", 4L));

        clientRepository.deleteById(saved.getId());

        assertFalse(clientRepository.existsById(saved.getId()));
    }
}
