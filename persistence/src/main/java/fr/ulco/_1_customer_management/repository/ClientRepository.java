package fr.ulco._1_customer_management.repository;

import fr.ulco._1_customer_management.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<ClientEntity, Long> {
    // Spring génère automatiquement les méthodes save(), findById(), findAll(), deleteById()...

    // Vous pouvez ajouter des recherches personnalisées simplement par le nom de la méthode :
    List<ClientEntity> findByNomContainingIgnoreCase(String nom);
}