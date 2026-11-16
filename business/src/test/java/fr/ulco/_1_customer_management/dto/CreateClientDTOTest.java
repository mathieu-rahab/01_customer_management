package fr.ulco._1_customer_management.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

// Vérifie les règles de validation portées par les annotations du DTO
class CreateClientDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private CreateClientDTO dto;

    @BeforeAll
    static void setUpBeforeClass() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @BeforeEach
    void setUp() {
        // Un client valide, que chaque test modifie sur un seul champ
        dto = new CreateClientDTO();
        dto.setNom("Dupont");
        dto.setPrenom("Jean");
        dto.setDateDeNaissance(LocalDate.of(1990, 5, 1));
        dto.setCodePostal("59000");
        dto.setVille("Lille");
    }

    private Set<String> champsEnErreur() {
        return validator.validate(dto).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void doitAccepterUnClientValide() {
        Set<ConstraintViolation<CreateClientDTO>> violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void doitRefuserUnNomVide(String nom) {
        dto.setNom(nom);

        assertEquals(Set.of("nom"), champsEnErreur());
    }

    @Test
    void doitRefuserUnNomTropLong() {
        dto.setNom("a".repeat(31));

        assertEquals(Set.of("nom"), champsEnErreur());
    }

    @Test
    void doitRefuserUnPrenomAbsent() {
        dto.setPrenom(null);

        assertEquals(Set.of("prenom"), champsEnErreur());
    }

    @Test
    void doitRefuserUneDateDeNaissanceAbsente() {
        dto.setDateDeNaissance(null);

        assertEquals(Set.of("dateDeNaissance"), champsEnErreur());
    }

    @Test
    void doitRefuserUneDateDeNaissanceDansLeFutur() {
        dto.setDateDeNaissance(LocalDate.now().plusDays(1));

        assertEquals(Set.of("dateDeNaissance"), champsEnErreur());
    }

    @Test
    void doitRefuserUneDateDeNaissanceAujourdhui() {
        dto.setDateDeNaissance(LocalDate.now());

        assertEquals(Set.of("dateDeNaissance"), champsEnErreur());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234", "123456", "59ab0"})
    void doitRefuserUnCodePostalInvalide(String codePostal) {
        dto.setCodePostal(codePostal);

        assertEquals(Set.of("codePostal"), champsEnErreur());
    }

    @Test
    void doitRefuserUnCodePostalVide() {
        dto.setCodePostal("");

        assertEquals(Set.of("codePostal"), champsEnErreur());
    }

    @Test
    void doitRefuserUneVilleTropLongue() {
        dto.setVille("a".repeat(41));

        assertEquals(Set.of("ville"), champsEnErreur());
    }

    @Test
    void doitRenvoyerLeMessageEnFrancais() {
        dto.setNom("");

        String message = validator.validate(dto).iterator().next().getMessage();

        assertEquals("Le nom est obligatoire", message);
    }
}
