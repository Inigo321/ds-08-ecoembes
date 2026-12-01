package es.deusto.sd.ecoembes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/**
 * Punto de entrada del Servidor Ecoembes (Prototipo 2).
 */
@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Servidor Ecoembes - API REST",
		version = "2.0",
		description = "Prototipo 2 del Servidor Ecoembes (DS-08). Persistencia con JPA + H2 y comunicación con los servicios externos PlasSB (REST) y ContSocket (Sockets)."))
public class EcoembesApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcoembesApplication.class, args);
	}
}
