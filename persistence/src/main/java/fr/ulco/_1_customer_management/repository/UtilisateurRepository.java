package fr.ulco._1_customer_management.repository;

import fr.ulco._1_customer_management.entity.UtilisateurEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<UtilisateurEntity, Long> {

    Optional<UtilisateurEntity> findByUsername(String username);

    boolean existsByUsername(String username);
}
