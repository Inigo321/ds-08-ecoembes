package es.deusto.sd.ecoembes.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.deusto.sd.ecoembes.dao.AsignacionRepository;
import es.deusto.sd.ecoembes.dao.ContenedorRepository;
import es.deusto.sd.ecoembes.dao.PlantaReciclajeRepository;
import es.deusto.sd.ecoembes.entity.Asignacion;
import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.entity.Empleado;
import es.deusto.sd.ecoembes.entity.LecturaContenedor;
import es.deusto.sd.ecoembes.entity.PlantaReciclaje;
import es.deusto.sd.ecoembes.external.IPlantaServiceGateway;
import es.deusto.sd.ecoembes.external.PlantaServiceGatewayFactory;
import es.deusto.sd.ecoembes.external.ServicioExternoException;

/**
 * AppService para las plantas de reciclaje.
 * Se comunica con los servicios externos de las plantas únicamente a través de la
 * interfaz IPlantaServiceGateway, por lo que no depende del tipo concreto de
 * servicio (REST o Sockets). Los gateways los crea la factoría.
 */
@Service
public class PlantaService {

	private static final Logger log = LoggerFactory.getLogger(PlantaService.class);

	private final PlantaReciclajeRepository plantaRepository;
	private final ContenedorRepository contenedorRepository;
	private final AsignacionRepository asignacionRepository;
	private final PlantaServiceGatewayFactory gatewayFactory;
	private final float pesoEnvaseToneladas;

	public PlantaService(PlantaReciclajeRepository plantaRepository, ContenedorRepository contenedorRepository,
			AsignacionRepository asignacionRepository, PlantaServiceGatewayFactory gatewayFactory,
			@Value("${ecoembes.peso-envase-toneladas}") float pesoEnvaseToneladas) {
		this.plantaRepository = plantaRepository;
		this.contenedorRepository = contenedorRepository;
		this.asignacionRepository = asignacionRepository;
		this.gatewayFactory = gatewayFactory;
		this.pesoEnvaseToneladas = pesoEnvaseToneladas;
	}

	/**
	 * Consulta a cada planta (a través de su Service Gateway) la capacidad disponible
	 * para una fecha. Solo se devuelven las plantas que tienen información para ese
	 * día y cuyo servicio externo responde.
	 */
	@Transactional(readOnly = true)
	public Map<PlantaReciclaje, Float> getCapacidadPlantas(LocalDate fecha) {
		Map<PlantaReciclaje, Float> resultado = new LinkedHashMap<>();

		for (PlantaReciclaje planta : plantaRepository.findAll()) {
			try {
				Float capacidad = gatewayFactory.crearGateway(planta).getCapacidad(fecha);

				if (capacidad != null) {
					resultado.put(planta, capacidad);
				}
			} catch (ServicioExternoException e) {
				log.warn("No se ha podido consultar la capacidad de {}: {}", planta.getNombre(), e.getMessage());
			}
		}

		return resultado;
	}

	/**
	 * Asigna contenedores a una planta para un día, teniendo en cuenta los envases
	 * de los contenedores y la capacidad disponible de la planta. Después notifica a
	 * la planta y guarda la asignación (con el empleado, para auditoría).
	 *
	 * @throws NoSuchElementException   si no existe la planta o algún contenedor
	 * @throws IllegalArgumentException si los datos no son válidos o no hay capacidad para esa fecha
	 * @throws IllegalStateException    si la planta no tiene capacidad suficiente
	 * @throws ServicioExternoException si no se puede comunicar con el servicio externo de la planta
	 */
	@Transactional
	public Asignacion asignarContenedores(String idPlanta, LocalDate fecha, List<String> idsContenedores, Empleado empleado) {
		PlantaReciclaje planta = plantaRepository.findById(idPlanta)
				.orElseThrow(() -> new NoSuchElementException("No existe la planta " + idPlanta));

		if (fecha == null || idsContenedores == null || idsContenedores.isEmpty()) {
			throw new IllegalArgumentException("Hay que indicar la fecha y al menos un contenedor");
		}

		List<Contenedor> contenedores = new ArrayList<>();
		int totalEnvases = 0;

		for (String id : new LinkedHashSet<>(idsContenedores)) { // se ignoran los ids repetidos
			Contenedor contenedor = contenedorRepository.findById(id)
					.orElseThrow(() -> new NoSuchElementException("No existe el contenedor " + id));
			LecturaContenedor ultimaLectura = contenedor.getUltimaLectura();

			contenedores.add(contenedor);
			totalEnvases += ultimaLectura == null ? 0 : ultimaLectura.getNumEnvases();
		}

		IPlantaServiceGateway gateway = gatewayFactory.crearGateway(planta);
		Float capacidad = gateway.getCapacidad(fecha);

		if (capacidad == null) {
			throw new IllegalArgumentException("La planta no tiene información de capacidad para " + fecha);
		}

		float toneladas = totalEnvases * pesoEnvaseToneladas;

		if (toneladas > capacidad) {
			throw new IllegalStateException("La planta no tiene capacidad suficiente");
		}

		if (!gateway.notificarAsignacion(fecha, contenedores.size(), totalEnvases, toneladas)) {
			throw new IllegalStateException("La planta ha rechazado la asignación");
		}

		Asignacion asignacion = new Asignacion(fecha, planta, contenedores, totalEnvases, toneladas, empleado);
		return asignacionRepository.save(asignacion);
	}
}
