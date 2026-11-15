package fr.ulco._1_customer_management.service;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.entity.ClientEntity;
import fr.ulco._1_customer_management.repository.ClientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    private static ClientEntity unClient(Long id, Long compteId) {
        ClientEntity entity = new ClientEntity();
        entity.setId(id);
        entity.setNom("Dupont");
        entity.setPrenom("Jean");
        entity.setDateDeNaissance(LocalDate.of(1990, 5, 1));
        entity.setCodePostal("59000");
        entity.setVille("Lille");
        entity.setCompteId(compteId);
        return entity;
    }

    @Test
    @DisplayName("findAll retourne tous les clients convertis en DTO")
    void doitRetournerTousLesClients() {
        // Arrange
        when(clientRepository.findAll()).thenReturn(List.of(unClient(1L, 4L), unClient(2L, 4L)));

        // Act
        List<ClientDTO> result = clientService.findAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Dupont", result.get(0).getNom());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("findAll retourne une liste vide quand il n'y a aucun client")
    void doitRetournerUneListeVideSansClient() {
        when(clientRepository.findAll()).thenReturn(List.of());

        List<ClientDTO> result = clientService.findAll();

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("findByCompteId retourne les clients du compte")
    void doitRetournerLesClientsDUnCompte() {
        when(clientRepository.findByCompteId(7L)).thenReturn(List.of(unClient(3L, 7L)));

        List<ClientDTO> result = clientService.findByCompteId(7L);

        assertEquals(1, result.size());
        assertEquals(7L, result.get(0).getCompteId());
        verify(clientRepository).findByCompteId(7L);
    }

    @Test
    @DisplayName("findById retourne le client quand il existe")
    void doitRetournerLeClientQuandIlExiste() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(unClient(1L, 4L)));

        Optional<ClientDTO> result = clientService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Jean", result.get().getPrenom());
    }

    @Test
    @DisplayName("findById retourne un Optional vide quand le client n'existe pas")
    void doitRetournerVideQuandLeClientNExistePas() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<ClientDTO> result = clientService.findById(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("create enregistre un nouveau client sans ID, rattaché au compte par défaut")
    void doitCreerLeClientAvecLeCompteParDefaut() {
        // Arrange
        CreateClientDTO dto = new CreateClientDTO();
        dto.setNom("Martin");
        dto.setPrenom("Paul");
        dto.setDateDeNaissance(LocalDate.of(1985, 2, 3));
        dto.setCodePostal("62000");
        dto.setVille("Arras");
        when(clientRepository.save(any(ClientEntity.class))).thenAnswer(invocation -> {
            ClientEntity saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        // Act
        ClientDTO result = clientService.create(dto);

        // Assert : l'entité envoyée au repository n'a pas d'ID et a le compte par défaut
        ArgumentCaptor<ClientEntity> captor = ArgumentCaptor.forClass(ClientEntity.class);
        verify(clientRepository).save(captor.capture());
        ClientEntity envoye = captor.getValue();
        assertEquals(4L, envoye.getCompteId());
        assertEquals("Martin", envoye.getNom());

        assertEquals(10L, result.getId());
        assertEquals("Arras", result.getVille());
        assertEquals(4L, result.getCompteId());
    }

    @Test
    @DisplayName("update met à jour le client existant en forçant l'ID de l'URL")
    void doitMettreAJourUnClientExistant() {
        ClientDTO dto = new ClientDTO();
        dto.setId(123L); // ID du corps différent de celui de l'URL : il doit être ignoré
        dto.setNom("Durand");
        dto.setPrenom("Marie");
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(clientRepository.save(any(ClientEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<ClientDTO> result = clientService.update(1L, dto);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("Durand", result.get().getNom());
    }

    @Test
    @DisplayName("update ne fait rien quand le client n'existe pas")
    void doitNePasMettreAJourUnClientInexistant() {
        when(clientRepository.existsById(99L)).thenReturn(false);

        Optional<ClientDTO> result = clientService.update(99L, new ClientDTO());

        assertTrue(result.isEmpty());
        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete supprime le client existant")
    void doitSupprimerUnClientExistant() {
        when(clientRepository.existsById(1L)).thenReturn(true);

        boolean result = clientService.delete(1L);

        assertTrue(result);
        verify(clientRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete retourne false quand le client n'existe pas")
    void doitNePasSupprimerUnClientInexistant() {
        when(clientRepository.existsById(99L)).thenReturn(false);

        boolean result = clientService.delete(99L);

        assertFalse(result);
        verify(clientRepository, never()).deleteById(any());
    }
}
