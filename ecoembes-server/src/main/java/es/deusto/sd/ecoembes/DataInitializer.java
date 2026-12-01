package es.deusto.sd.ecoembes;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import es.deusto.sd.ecoembes.dao.ContenedorRepository;
import es.deusto.sd.ecoembes.dao.EmpleadoRepository;
import es.deusto.sd.ecoembes.dao.PlantaReciclajeRepository;
import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.entity.Empleado;
import es.deusto.sd.ecoembes.entity.LecturaContenedor;
import es.deusto.sd.ecoembes.entity.NivelLlenado;
import es.deusto.sd.ecoembes.entity.PlantaReciclaje;
import es.deusto.sd.ecoembes.entity.TipoPlanta;

/**
 * Carga los datos de prueba en la base de datos la primera vez que se arranca el
 * servidor (si la BD ya tiene datos no se toca).
 */
@Configuration
public class DataInitializer {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	@Bean
	CommandLineRunner cargarDatosPrueba(EmpleadoRepository empleadoRepository,
			ContenedorRepository contenedorRepository, PlantaReciclajeRepository plantaRepository) {
		return args -> {
			if (empleadoRepository.count() == 0) {
				empleadoRepository.save(new Empleado("ana.garcia@ecoembes.es", "Ana García", "1234"));
				empleadoRepository.save(new Empleado("jon.etxebarria@ecoembes.es", "Jon Etxebarria", "abcd"));
				log.info("Empleados de prueba guardados en la BD");
			}

			if (plantaRepository.count() == 0) {
				plantaRepository.save(new PlantaReciclaje("PlasSB", "PlasSB Ltd.", TipoPlanta.PLASSB));
				plantaRepository.save(new PlantaReciclaje("ContSocket", "ContSocket Ltd.", TipoPlanta.CONTSOCKET));
				log.info("Plantas de reciclaje guardadas en la BD");
			}

			if (contenedorRepository.count() == 0) {
				// 4 contenedores en 3 zonas con lecturas de los últimos 5 días
				contenedorRepository.save(crearContenedor("C-001", "Avenida de las Universidades 24, Bilbao", "48007", 1000, new int[] { 300, 450, 600, 720, 850 }));
				contenedorRepository.save(crearContenedor("C-002", "Calle Lehendakari Aguirre 3, Bilbao", "48014", 800, new int[] { 100, 160, 210, 260, 300 }));
				contenedorRepository.save(crearContenedor("C-003", "Calle Ribera de Deusto 50, Bilbao", "48014", 1200, new int[] { 900, 1000, 1100, 1150, 1200 }));
				contenedorRepository.save(crearContenedor("C-004", "Gran Vía 1, Bilbao", "48001", 1000, new int[] { 200, 350, 500, 650, 700 }));
				log.info("Contenedores de prueba guardados en la BD");
			}
		};
	}

	private Contenedor crearContenedor(String id, String direccion, String cp, int capacidad, int[] envases) {
		Contenedor contenedor = new Contenedor(id, direccion, cp, capacidad);
		LocalDate hoy = LocalDate.now();

		for (int i = 0; i < envases.length; i++) {
			LocalDate fecha = hoy.minusDays(envases.length - 1 - i);
			contenedor.addLectura(new LecturaContenedor(fecha, envases[i], calcularNivel(envases[i], capacidad)));
		}

		return contenedor;
	}

	// Solo para generar los datos de prueba (en el sistema real el nivel lo estima el sensor)
	private NivelLlenado calcularNivel(int envases, int capacidad) {
		float porcentaje = (float) envases / capacidad;

		if (porcentaje >= 0.9f) {
			return NivelLlenado.ROJO;
		} else if (porcentaje >= 0.6f) {
			return NivelLlenado.NARANJA;
		} else {
			return NivelLlenado.VERDE;
		}
	}
}
