package fr.ulco._1_customer_management.controllers.customer;

import fr.ulco._1_customer_management.security.UtilisateurDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Test de la route Front du formulaire de création
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientViewControllerIT {

    private static final String URL = "/clients/create";

    // Visiteur non connecté
    @Autowired
    private MockMvc mockMvcAnonyme;

    // Utilisateur connecté (session simulée) avec jeton CSRF valide
    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UtilisateurDetailsService utilisateurDetailsService;

    @Value("${app.seed.user.username}")
    private String userUsername;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .defaultRequest(get("/")
                        .with(user(utilisateurDetailsService.loadUserByUsername(userUsername)))
                        .with(csrf()))
                .build();
    }

    @Test
    void doitRedirigerVersLeLoginSansConnexion() throws Exception {
        mockMvcAnonyme.perform(get(URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void doitDeconnecterEtAfficherLaPageDeConnexion() throws Exception {
        mockMvc.perform(post("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        mockMvcAnonyme.perform(get("/login?logout"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("You have been signed out")));
    }

    @Test
    void doitRefuserUnEnvoiSansJetonCsrf() throws Exception {
        mockMvcAnonyme.perform(post(URL)
                        .with(user(utilisateurDetailsService.loadUserByUsername(userUsername)))
                        .param("nom", "Martin"))
                .andExpect(status().isForbidden());
    }

    @Test
    void doitAfficherLUtilisateurConnecte() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Connecté en tant que")))
                .andExpect(content().string(containsString("Se déconnecter")));
    }

    @Test
    void doitAfficherLeFormulaire() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(view().name("create-form"))
                .andExpect(model().attributeExists("client"))
                .andExpect(content().string(containsString("Créer un client")));
    }

    @Test
    void doitCreerLeClientEtRediriger() throws Exception {
        mockMvc.perform(post(URL)
                        .param("nom", "Martin")
                        .param("prenom", "Paul")
                        .param("dateDeNaissance", "1985-02-03")
                        .param("codePostal", "62000")
                        .param("ville", "Arras"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(URL))
                .andExpect(flash().attribute("success", "Client Paul Martin créé."));
    }

    @Test
    void doitReafficherLeFormulaireAvecLesErreurs() throws Exception {
        mockMvc.perform(post(URL)
                        .param("nom", "")
                        .param("prenom", "Paul")
                        .param("dateDeNaissance", "1985-02-03")
                        .param("codePostal", "12")
                        .param("ville", "Arras"))
                .andExpect(status().isOk())
                .andExpect(view().name("create-form"))
                .andExpect(model().attributeHasFieldErrors("client", "nom", "codePostal"))
                .andExpect(content().string(containsString("Le nom est obligatoire")))
                .andExpect(content().string(containsString("Le code postal doit contenir 5 chiffres")))
                // La valeur saisie est conservée
                .andExpect(content().string(containsString("value=\"Paul\"")));
    }

    @Test
    void doitAfficherUnMessageLisiblePourUneDateInvalide() throws Exception {
        mockMvc.perform(post(URL)
                        .param("nom", "Martin")
                        .param("prenom", "Paul")
                        .param("dateDeNaissance", "pas-une-date")
                        .param("codePostal", "62000")
                        .param("ville", "Arras"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("client", "dateDeNaissance"))
                .andExpect(content().string(containsString("La date est invalide")));
    }
}
