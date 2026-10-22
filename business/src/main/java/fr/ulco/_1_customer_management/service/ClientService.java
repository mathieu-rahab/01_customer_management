package fr.ulco._1_customer_management.service;
import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.mapper.ClientMapper;
import fr.ulco._1_customer_management.entity.ClientEntity;
import fr.ulco._1_customer_management.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    // Injection du repository via le constructeur (bonne pratique Spring)
    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    // READ ALL : Récupérer tous les clients
    public List<ClientDTO> findAll() {
        return clientRepository.findAll()
                .stream()
                .map(ClientMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<ClientDTO> findByCompteId(Long compteId) {
        return clientRepository.findByCompteId(compteId)
                .stream()
                .map(ClientMapper::toDTO)
                .collect(Collectors.toList());
    }

    // READ ONE : Récupérer un client par son ID
    public Optional<ClientDTO> findById(Long id) {
        return clientRepository.findById(id)
                .map(ClientMapper::toDTO);
    }

    // CREATE : Créer un nouveau client
    public ClientDTO create(ClientDTO clientDTO) {
        // On s'assure que l'ID est null pour forcer une création (INSERT)
        clientDTO.setId(null);
        clientDTO.setCompteId(4L); // Compte par défaut
        ClientEntity entityToSave = ClientMapper.toEntity(clientDTO);
        ClientEntity savedEntity = clientRepository.save(entityToSave);
        return ClientMapper.toDTO(savedEntity);
    }

    // UPDATE : Mettre à jour un client existant
    public Optional<ClientDTO> update(Long id, ClientDTO clientDTO) {
        if (!clientRepository.existsById(id)) {
            return Optional.empty();
        }
        clientDTO.setId(id);
        ClientEntity entityToUpdate = ClientMapper.toEntity(clientDTO);
        ClientEntity updatedEntity = clientRepository.save(entityToUpdate);
        return Optional.of(ClientMapper.toDTO(updatedEntity));
    }

    // DELETE : Supprimer un client
    public boolean delete(Long id) {
        if (!clientRepository.existsById(id)) {
            return false;
        }
        clientRepository.deleteById(id);
        return true;
    }
}
