package fr.ulco._1_customer_management.security;

import fr.ulco._1_customer_management.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Recherche d'un utilisateur en base, utilisée par le login (formulaire et JWT) et par le filtre JWT
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UtilisateurPrincipal loadUserByUsername(String username) {
        return utilisateurRepository.findByUsername(username)
                .map(UtilisateurPrincipal::from)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }
}
