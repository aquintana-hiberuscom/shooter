package com.shooter.config.cucumber;

import com.shooter.ShooterApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Configuración de contexto Spring para los tests de Cucumber.
 * <p>
 * Le dice a Cucumber que use el ApplicationContext de Spring Boot,
 * lo que permite inyectar beans (@Autowired / @RequiredArgsConstructor)
 * en los Step Definitions y Hooks.
 * <p>
 * El perfil "test" carga application-test.yml donde se puede sobreescribir
 * la URL del servidor bajo prueba.
 */
@CucumberContextConfiguration
@SpringBootTest(classes = ShooterApplication.class,
                webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
public class CucumberSpringConfig {
    // Clase de configuración — no requiere implementación
}
