package fr.ulco._1_customer_management.controllers.customer;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.exceptions.ResourceNotFoundException;
import fr.ulco._1_customer_management.security.UtilisateurPrincipal;
import fr.ulco._1_customer_management.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ADMIN : accès à tous les clients. USER : uniquement aux clients de son compte.
@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients", description = "API CRUD pour la gestion des clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    @Operation(summary = "Récupérer la liste des clients (tous pour un admin, ceux de son compte pour un utilisateur)")
    public List<ClientDTO> getAllClients(@AuthenticationPrincipal UtilisateurPrincipal utilisateur) {
        if (utilisateur.isAdmin()) {
            return clientService.findAll();
        }
        return clientService.findByCompteId(utilisateur.getCompteId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un client par son ID")
    public ClientDTO getClientById(@PathVariable Long id, @AuthenticationPrincipal UtilisateurPrincipal utilisateur) {
        ClientDTO client = clientService.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        verifierAcces(utilisateur, client.getCompteId());
        return client;
    }

    @GetMapping("/compte/{compteId}")
    @Operation(summary = "Récupérer tous les clients rattachés à un ID de compte")
    public List<ClientDTO> getClientsByCompteId(@PathVariable Long compteId,
                                                @AuthenticationPrincipal UtilisateurPrincipal utilisateur) {
        verifierAcces(utilisateur, compteId);
        return clientService.findByCompteId(compteId);
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau client (rattaché au compte de l'utilisateur)")
    public ResponseEntity<ClientDTO> createClient(@Valid @RequestBody CreateClientDTO clientDTO,
                                                  @AuthenticationPrincipal UtilisateurPrincipal utilisateur) {
        ClientDTO created = clientService.create(clientDTO, compteDeCreation(utilisateur));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un client existant")
    public ClientDTO updateClient(@PathVariable Long id, @RequestBody ClientDTO clientDTO,
                                  @AuthenticationPrincipal UtilisateurPrincipal utilisateur) {
        ClientDTO existant = clientService.findById(id)
                .orElseThrow(ResourceNotFoundException::new);
        verifierAcces(utilisateur, existant.getCompteId());
        // Un utilisateur ne peut pas déplacer un client vers un autre compte
        if (!utilisateur.isAdmin()) {
            clientDTO.setCompteId(utilisateur.getCompteId());
        }
        return clientService.update(id, clientDTO)
                .orElseThrow(ResourceNotFoundException::new);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un client (administrateur uniquement)")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        if (!clientService.delete(id)) {
            throw new ResourceNotFoundException();
        }
        return ResponseEntity.noContent().build();
    }

    // Les droits sont vérifiés côté serveur, sur chaque ressource
    private static void verifierAcces(UtilisateurPrincipal utilisateur, Long compteId) {
        if (!utilisateur.peutAccederAuCompte(compteId)) {
            throw new AccessDeniedException("Accès refusé au compte " + compteId);
        }
    }

    static Long compteDeCreation(UtilisateurPrincipal utilisateur) {
        return utilisateur.isAdmin() ? ClientService.COMPTE_PAR_DEFAUT : utilisateur.getCompteId();
    }
}
