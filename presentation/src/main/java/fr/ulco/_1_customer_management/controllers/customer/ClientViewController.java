package fr.ulco._1_customer_management.controllers.customer;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
public class ClientViewController {

    private final ClientService clientService;

    public ClientViewController(ClientService clientService) {
        this.clientService = clientService;
    }

    // Affiche le formulaire de création
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("client", new CreateClientDTO());
        return "create-form";
    }

    // Traite la soumission du formulaire
    @PostMapping("/create")
    public String createClient(@Valid @ModelAttribute("client") CreateClientDTO clientDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        // En cas d'erreur, on réaffiche le formulaire avec les messages et les valeurs saisies
        if (bindingResult.hasErrors()) {
            return "create-form";
        }
        ClientDTO created = clientService.create(clientDTO);
        redirectAttributes.addFlashAttribute("success",
                "Client " + created.getPrenom() + " " + created.getNom() + " créé.");
        return "redirect:/clients/create";
    }
}
