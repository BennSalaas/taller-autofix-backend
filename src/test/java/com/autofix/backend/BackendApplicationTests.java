package com.autofix.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.jwt.secret=clave-de-pruebas-con-mas-de-32-caracteres-1234")
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}
}