package fr.ulco._1_customer_management;

import org.springframework.boot.autoconfigure.SpringBootApplication;

// Le module persistence n'a pas de classe @SpringBootApplication :
// @DataJpaTest a besoin de celle-ci pour trouver la configuration (entités, repositories)
@SpringBootApplication
public class TestPersistenceApplication {
}
