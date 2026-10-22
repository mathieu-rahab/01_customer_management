package fr.ulco._1_customer_management.exceptions;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException() {
        super("Pas de ressource trouvée avec ces identifiants");
    }
}
