package fr.ulco._1_customer_management.controllers.customer;

import fr.ulco._1_customer_management.dto.ClientDTO;
import fr.ulco._1_customer_management.dto.CreateClientDTO;
import fr.ulco._1_customer_management.service.ClientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Appels HTTP sur les routes de l'API, à travers toutes les couches (controller -> service -> H2)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientControllerIT {

    private static final String URL = "/api/clients";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientService clientService;

    private ClientDTO unClientEnBase() {
        CreateClientDTO dto = new CreateClientDTO();
        dto.setNom("Dupont");
        dto.setPrenom("Jean");
        dto.setDateDeNaissance(LocalDate.of(1990, 5, 1));
        dto.setCodePostal("59000");
        dto.setVille("Lille");
        return clientService.create(dto);
    }

    @Test
    void doitCreerUnClientEtIgnorerLIdEnvoye() throws Exception {
        String body = """
                {"id": 999, "compteId": 7, "nom": "Martin", "prenom": "Paul",
                 "dateDeNaissance": "1985-02-03", "codePostal": "62000", "ville": "Arras"}
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.id").value(not(999)))
                .andExpect(jsonPath("$.compteId").value(4))
                .andExpect(jsonPath("$.nom").value("Martin"))
                .andExpect(jsonPath("$.dateDeNaissance").value("1985-02-03"));
    }

    @Test
    void doitRefuserUnClientInvalide() throws Exception {
        String body = """
                {"nom": "", "prenom": "Paul", "dateDeNaissance": "2999-01-01",
                 "codePostal": "abc", "ville": "Arras"}
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRES_INVALIDES"))
                .andExpect(jsonPath("$.message", containsString("nom : Le nom est obligatoire")))
                .andExpect(jsonPath("$.message", containsString("codePostal : Le code postal doit contenir 5 chiffres")))
                .andExpect(jsonPath("$.message", containsString("dateDeNaissance : La date de naissance doit être dans le passé")));
    }

    @Test
    void doitRefuserUnJsonMalForme() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"nom\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("REQUETE_INVALIDE"));
    }

    @Test
    void doitRetournerUnClientExistant() throws Exception {
        ClientDTO client = unClientEnBase();

        mockMvc.perform(get(URL + "/" + client.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Dupont"))
                .andExpect(jsonPath("$.ville").value("Lille"));
    }

    @Test
    void doitRetournerUne404PourUnClientInexistant() throws Exception {
        mockMvc.perform(get(URL + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"))
                .andExpect(jsonPath("$.message").value("Pas de ressource trouvée avec ces identifiants"));
    }

    @Test
    void doitRefuserUnIdNonNumerique() throws Exception {
        mockMvc.perform(get(URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRES_INVALIDES"))
                .andExpect(jsonPath("$.message", containsString("'id'")));
    }

    @Test
    void doitListerLesClients() throws Exception {
        unClientEnBase();

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom", notNullValue()));
    }

    @Test
    void doitListerLesClientsDUnCompte() throws Exception {
        unClientEnBase();

        mockMvc.perform(get(URL + "/compte/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].compteId", everyItem(is(4))));
    }

    @Test
    void doitModifierUnClient() throws Exception {
        ClientDTO client = unClientEnBase();
        String body = """
                {"nom": "Dupont", "prenom": "Jean", "dateDeNaissance": "1990-05-01",
                 "codePostal": "62000", "ville": "Arras", "compteId": 4}
                """;

        mockMvc.perform(put(URL + "/" + client.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(client.getId()))
                .andExpect(jsonPath("$.ville").value("Arras"));
    }

    @Test
    void doitRetournerUne404EnModifiantUnClientInexistant() throws Exception {
        mockMvc.perform(put(URL + "/999999").contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"X\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void doitSupprimerUnClient() throws Exception {
        ClientDTO client = unClientEnBase();

        mockMvc.perform(delete(URL + "/" + client.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(URL + "/" + client.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerUne404EnSupprimantUnClientInexistant() throws Exception {
        mockMvc.perform(delete(URL + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }
}
