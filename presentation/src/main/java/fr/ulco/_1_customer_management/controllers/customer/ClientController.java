package fr.ulco._1_customer_management.controllers.customer;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.exceptions.ResourceNotFoundException;
import fr.ulco._1_customer_management.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients", description = "API CRUD pour la gestion des clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    @Operation(summary = "Récupérer la liste de tous les clients")
    public List<ClientDTO> getAllClients() {
        return clientService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un client par son ID")
    public ClientDTO getClientById(@PathVariable Long id) {
        return clientService.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
    }

    @GetMapping("/compte/{compteId}")
    @Operation(summary = "Récupérer tous les clients rattachés à un ID de compte")
    public List<ClientDTO> getClientsByCompteId(@PathVariable Long compteId) {
        return clientService.findByCompteId(compteId);
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau client")
    public ResponseEntity<ClientDTO> createClient(@Valid @RequestBody CreateClientDTO clientDTO) {
        ClientDTO created = clientService.create(clientDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un client existant")
    public ClientDTO updateClient(@PathVariable Long id, @RequestBody ClientDTO clientDTO) {
        return clientService.update(id, clientDTO)
                .orElseThrow(ResourceNotFoundException::new);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un client")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        if (!clientService.delete(id)) {
            throw new ResourceNotFoundException();
        }
        return ResponseEntity.noContent().build();
    }
}
