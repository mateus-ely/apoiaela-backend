package br.com.apoiaela;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

<<<<<<< HEAD
@ActiveProfiles("test")
@SpringBootTest
=======
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:apoiaela_context;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
>>>>>>> df4cd4f (test - add domain persistence tests)
class ApoiaelaBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
