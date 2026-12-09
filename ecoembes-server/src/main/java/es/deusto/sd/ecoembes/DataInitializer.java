package es.deusto.sd.ecoembes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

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
 * Los datos no están en el código: se leen de los ficheros CSV de
 * src/main/resources/datos (un registro por línea, campos separados por ';',
 * las líneas que empiezan por '#' son comentarios).
 */
@Configuration
public class DataInitializer {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	private static final String FICHERO_EMPLEADOS = "datos/empleados.csv";
	private static final String FICHERO_PLANTAS = "datos/plantas.csv";
	private static final String FICHERO_CONTENEDORES = "datos/contenedores.csv";

	@Bean
	CommandLineRunner cargarDatosPrueba(EmpleadoRepository empleadoRepository,
			ContenedorRepository contenedorRepository, PlantaReciclajeRepository plantaRepository) {
		return args -> {
			if (empleadoRepository.count() == 0) {
				for (String[] campos : leerCsv(FICHERO_EMPLEADOS, 3)) {
					empleadoRepository.save(new Empleado(campos[0], campos[1], campos[2]));
				}
				log.info("Empleados de prueba guardados en la BD");
			}

			if (plantaRepository.count() == 0) {
				for (String[] campos : leerCsv(FICHERO_PLANTAS, 3)) {
					plantaRepository.save(new PlantaReciclaje(campos[0], campos[1], TipoPlanta.valueOf(campos[2])));
				}
				log.info("Plantas de reciclaje guardadas en la BD");
			}

			if (contenedorRepository.count() == 0) {
				for (String[] campos : leerCsv(FICHERO_CONTENEDORES, 5)) {
					contenedorRepository.save(crearContenedor(campos[0], campos[1], campos[2],
							Integer.parseInt(campos[3]), parsearEnvases(campos[4])));
				}
				log.info("Contenedores de prueba guardados en la BD");
			}
		};
	}

	/**
	 * Lee un fichero CSV del classpath y devuelve sus registros (sin comentarios ni
	 * líneas vacías). Cada registro debe tener exactamente numCampos campos.
	 */
	private List<String[]> leerCsv(String ruta, int numCampos) throws IOException {
		List<String[]> registros = new ArrayList<>();

		try (BufferedReader lector = new BufferedReader(
				new InputStreamReader(new ClassPathResource(ruta).getInputStream(), StandardCharsets.UTF_8))) {
			String linea;
			int numLinea = 0;

			while ((linea = lector.readLine()) != null) {
				numLinea++;
				linea = linea.strip();

				if (linea.isEmpty() || linea.startsWith("#")) {
					continue;
				}

				String[] campos = linea.split(";", -1);

				if (campos.length != numCampos) {
					throw new IllegalStateException(String.format("%s, línea %d: se esperaban %d campos y hay %d",
							ruta, numLinea, numCampos, campos.length));
				}

				for (int i = 0; i < campos.length; i++) {
					campos[i] = campos[i].strip();
				}

				registros.add(campos);
			}
		}

		return registros;
	}

	// "300,450,600" -> {300, 450, 600}
	private int[] parsearEnvases(String texto) {
		String[] partes = texto.split(",");
		int[] envases = new int[partes.length];

		for (int i = 0; i < partes.length; i++) {
			envases[i] = Integer.parseInt(partes[i].strip());
		}

		return envases;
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
