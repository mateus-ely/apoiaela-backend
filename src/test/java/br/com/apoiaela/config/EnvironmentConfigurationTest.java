package br.com.apoiaela.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "DB_URL=jdbc:h2:mem:environmentconfigtest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "DB_USERNAME=sa",
        "DB_PASSWORD=",
        "JWT_SECRET=test-only-signing-secret-for-environment-configuration",
        "CORS_ALLOWED_ORIGINS=http://localhost:5173",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
class EnvironmentConfigurationTest {

    @Autowired
    private Environment environment;

    @Test
    void iniciaComConfiguracaoDemonstrativaSemCredenciaisExternas() {
        assertEquals(
                "jdbc:h2:mem:environmentconfigtest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                environment.getProperty("spring.datasource.url")
        );
        assertEquals("sa", environment.getProperty("spring.datasource.username"));
        assertEquals("test-only-signing-secret-for-environment-configuration",
                environment.getProperty("app.jwt.secret"));
        assertEquals("http://localhost:5173",
                environment.getProperty("CORS_ALLOWED_ORIGINS"));
        assertEquals("false", environment.getProperty("app.admin.bootstrap.enabled"));
    }
}
