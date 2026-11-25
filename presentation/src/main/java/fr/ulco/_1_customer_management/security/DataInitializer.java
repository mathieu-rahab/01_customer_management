package fr.ulco._1_customer_management.security;

import fr.ulco._1_customer_management.entity.Role;
import fr.ulco._1_customer_management.entity.UtilisateurEntity;
import fr.ulco._1_customer_management.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Insère au démarrage un administrateur et un utilisateur rattaché au compte 4, s'ils n'existent pas déjà
@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.username}")
    private String adminUsername;
    @Value("${app.seed.admin.password}")
    private String adminPassword;
    @Value("${app.seed.user.username}")
    private String userUsername;
    @Value("${app.seed.user.password}")
    private String userPassword;
    @Value("${app.seed.user.compte-id}")
    private Long userCompteId;

    public DataInitializer(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        creerSiAbsent(adminUsername, adminPassword, Role.ADMIN, null);
        creerSiAbsent(userUsername, userPassword, Role.USER, userCompteId);
    }

    private void creerSiAbsent(String username, String password, Role role, Long compteId) {
        if (!utilisateurRepository.existsByUsername(username)) {
            utilisateurRepository.save(new UtilisateurEntity(username, passwordEncoder.encode(password), role, compteId));
        }
    }
}
