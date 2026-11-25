package fr.ulco._1_customer_management.controllers.auth;

import fr.ulco._1_customer_management.entity.Role;
import fr.ulco._1_customer_management.entity.UtilisateurEntity;
import fr.ulco._1_customer_management.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIT {

    private static final String URL = "/api/auth/login";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.username}")
    private String adminUsername;
    @Value("${app.seed.admin.password}")
    private String adminPassword;
    @Value("${app.seed.user.username}")
    private String userUsername;
    @Value("${app.seed.user.password}")
    private String userPassword;

    private static String body(String username, String password) {
        return "{\"username\": \"" + username + "\", \"password\": \"" + password + "\"}";
    }

    @Test
    void doitAvoirInsereLAdminEtLUtilisateurAuDemarrage() {
        UtilisateurEntity admin = utilisateurRepository.findByUsername(adminUsername).orElseThrow();
        UtilisateurEntity user = utilisateurRepository.findByUsername(userUsername).orElseThrow();

        assertEquals(Role.ADMIN, admin.getRole());
        assertNull(admin.getCompteId());
        assertEquals(Role.USER, user.getRole());
        assertEquals(4L, user.getCompteId());
        // Mot de passe haché avec BCrypt
        assertNotEquals(userPassword, user.getPassword());
        assertTrue(passwordEncoder.matches(userPassword, user.getPassword()));
    }

    @Test
    void doitConnecterLAdminEtRenvoyerUnJeton() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(adminUsername, adminPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.expiresIn").value(3600000));
    }

    @Test
    void doitConnecterLUtilisateurAvecSonCompte() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(userUsername, userPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.compteId").value(4));
    }

    @Test
    void doitRefuserUnMauvaisMotDePasse() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(adminUsername, "mauvais")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("IDENTIFIANTS_INVALIDES"));
    }

    @Test
    void doitRefuserUnUtilisateurInconnu() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body("inconnu", "x")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("IDENTIFIANTS_INVALIDES"));
    }

    @Test
    void doitRefuserDesIdentifiantsVides() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body("", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRES_INVALIDES"));
    }
}
