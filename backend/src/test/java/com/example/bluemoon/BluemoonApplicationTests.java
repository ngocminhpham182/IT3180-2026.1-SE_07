package com.example.bluemoon;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Chạy trên H2 trong bộ nhớ để không phụ thuộc PostgreSQL và application.properties của máy.
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:contextloads;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false",
		"jwt.secret=test-only-jwt-secret-key-with-at-least-32-bytes"
})
class BluemoonApplicationTests {

	@Test
	void contextLoads() {
	}

}
