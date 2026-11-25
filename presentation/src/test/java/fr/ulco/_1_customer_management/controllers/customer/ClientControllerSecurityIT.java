package fr.ulco._1_customer_management.controllers.customer;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.service.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Règles d'accès de l'API : jeton obligatoire, ADMIN sur tout, USER limité au compte 4
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientControllerSecurityIT {

    private static final String URL = "/api/clients";
    private static final String BEARER = "Bearer ";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.seed.admin.username}")
    private String adminUsername;
    @Value("${app.seed.admin.password}")
    private String adminPassword;
    @Value("${app.seed.user.username}")
    private String userUsername;
    @Value("${app.seed.user.password}")
    private String userPassword;

    private String jetonAdmin;
    private String jetonUser;
    private ClientDTO clientCompte4;
    private ClientDTO clientCompte7;

    @BeforeEach
    void setUp() throws Exception {
        // Jetons obtenus par la vraie route de connexion
        jetonAdmin = seConnecter(adminUsername, adminPassword);
        jetonUser = seConnecter(userUsername, userPassword);
        clientCompte4 = clientService.create(unClient("Dupont"), 4L);
        clientCompte7 = clientService.create(unClient("Autre"), 7L);
    }

    private String seConnecter(String username, String password) throws Exception {
        String reponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"" + username + "\", \"password\": \"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return BEARER + objectMapper.readTree(reponse).get("token").asText();
    }

    private static CreateClientDTO unClient(String nom) {
        CreateClientDTO dto = new CreateClientDTO();
        dto.setNom(nom);
        dto.setPrenom("Jean");
        dto.setDateDeNaissance(LocalDate.of(1990, 5, 1));
        dto.setCodePostal("59000");
        dto.setVille("Lille");
        return dto;
    }

    // --- Authentification ---

    @Test
    void doitRefuserUneRequeteSansJeton() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NON_AUTHENTIFIE"));
    }

    @Test
    void doitRefuserUnJetonInvalide() throws Exception {
        mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, BEARER + "faux.jeton.jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NON_AUTHENTIFIE"));
    }

    // --- ADMIN ---

    @Test
    void doitPermettreALAdminDeVoirTousLesComptes() throws Exception {
        mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, jetonAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItems(clientCompte4.getId().intValue(), clientCompte7.getId().intValue())));

        mockMvc.perform(get(URL + "/" + clientCompte7.getId()).header(HttpHeaders.AUTHORIZATION, jetonAdmin))
                .andExpect(status().isOk());
    }

    @Test
    void doitPermettreALAdminDeSupprimer() throws Exception {
        mockMvc.perform(delete(URL + "/" + clientCompte7.getId()).header(HttpHeaders.AUTHORIZATION, jetonAdmin))
                .andExpect(status().isNoContent());
    }

    // --- USER (compte 4) ---

    @Test
    void doitLimiterLaListeDeLUtilisateurASonCompte() throws Exception {
        mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, jetonUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].compteId", everyItem(is(4))))
                .andExpect(jsonPath("$[*].id", hasItem(clientCompte4.getId().intValue())))
                .andExpect(jsonPath("$[*].id", not(hasItem(clientCompte7.getId().intValue()))));
    }

    @Test
    void doitPermettreALUtilisateurDeVoirUnClientDeSonCompte() throws Exception {
        mockMvc.perform(get(URL + "/" + clientCompte4.getId()).header(HttpHeaders.AUTHORIZATION, jetonUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Dupont"));
    }

    @Test
    void doitInterdireALUtilisateurUnClientDUnAutreCompte() throws Exception {
        mockMvc.perform(get(URL + "/" + clientCompte7.getId()).header(HttpHeaders.AUTHORIZATION, jetonUser))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }

    @Test
    void doitInterdireALUtilisateurLaListeDUnAutreCompte() throws Exception {
        mockMvc.perform(get(URL + "/compte/7").header(HttpHeaders.AUTHORIZATION, jetonUser))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));

        mockMvc.perform(get(URL + "/compte/4").header(HttpHeaders.AUTHORIZATION, jetonUser))
                .andExpect(status().isOk());
    }

    @Test
    void doitRattacherLeClientCreeAuCompteDeLUtilisateur() throws Exception {
        String body = """
                {"nom": "Martin", "prenom": "Paul", "dateDeNaissance": "1985-02-03",
                 "codePostal": "62000", "ville": "Arras", "compteId": 7}
                """;

        mockMvc.perform(post(URL).header(HttpHeaders.AUTHORIZATION, jetonUser)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.compteId").value(4));
    }

    @Test
    void doitEmpecherLUtilisateurDeDeplacerUnClientVersUnAutreCompte() throws Exception {
        String body = """
                {"nom": "Dupont", "prenom": "Jean", "dateDeNaissance": "1990-05-01",
                 "codePostal": "62000", "ville": "Arras", "compteId": 7}
                """;

        mockMvc.perform(put(URL + "/" + clientCompte4.getId()).header(HttpHeaders.AUTHORIZATION, jetonUser)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ville").value("Arras"))
                .andExpect(jsonPath("$.compteId").value(4));
    }

    @Test
    void doitInterdireALUtilisateurDeModifierUnClientDUnAutreCompte() throws Exception {
        mockMvc.perform(put(URL + "/" + clientCompte7.getId()).header(HttpHeaders.AUTHORIZATION, jetonUser)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\": \"Pirate\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }

    @Test
    void doitInterdireLaSuppressionALUtilisateur() throws Exception {
        mockMvc.perform(delete(URL + "/" + clientCompte4.getId()).header(HttpHeaders.AUTHORIZATION, jetonUser))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }
}
