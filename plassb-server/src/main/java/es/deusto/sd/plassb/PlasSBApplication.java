package es.deusto.sd.plassb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/**
 * Punto de entrada del servicio externo de la planta de reciclaje PlasSB Ltd.
 */
@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Servidor PlasSB - API REST",
		version = "1.0",
		description = "Servicio externo de la planta de reciclaje PlasSB Ltd. (DS-08). Persistencia con JPA + H2."))
public class PlasSBApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlasSBApplication.class, args);
	}
}
