package cl.backend.javaSpring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:context_test",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"supabase.jwt-secret=test-secret-key-at-least-32-bytes-long!"
})
class JavaSpringApplicationTests {

	@Test
	void contextLoads() {
	}

}