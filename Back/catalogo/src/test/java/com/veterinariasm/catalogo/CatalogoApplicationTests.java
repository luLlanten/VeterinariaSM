package com.veterinariasm.catalogo;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Disabled("Levanta todo el microservicio: necesita MySQL y Eureka encendidos y recrea las tablas (ddl-auto create). Las pruebas unitarias cubren la logica sin base de datos.")
@SpringBootTest
class CatalogoApplicationTests {

	@Test
	void contextLoads() {
	}

}
