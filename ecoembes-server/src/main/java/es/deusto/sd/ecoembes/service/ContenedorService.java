package es.deusto.sd.ecoembes.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.deusto.sd.ecoembes.dao.ContenedorRepository;
import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.entity.LecturaContenedor;
import es.deusto.sd.ecoembes.entity.NivelLlenado;

/**
 * AppService para la gestión de los contenedores (persistidos mediante el DAO).
 */
@Service
public class ContenedorService {

	private final ContenedorRepository contenedorRepository;

	public ContenedorService(ContenedorRepository contenedorRepository) {
		this.contenedorRepository = contenedorRepository;
	}

	/** Alta de un contenedor nuevo (vacío). Lanza IllegalArgumentException si el id ya existe. */
	@Transactional
	public Contenedor crearContenedor(String id, String direccion, String codigoPostal, int capacidad) {
		if (contenedorRepository.existsById(id)) {
			throw new IllegalArgumentException("Ya existe un contenedor con id " + id);
		}

		Contenedor contenedor = new Contenedor(id, direccion, codigoPostal, capacidad);
		contenedor.addLectura(new LecturaContenedor(LocalDate.now(), 0, NivelLlenado.VERDE));

		return contenedorRepository.save(contenedor);
	}

	/** Todos los contenedores con su información actual. */
	@Transactional(readOnly = true)
	public List<Contenedor> getContenedores() {
		return contenedorRepository.findAll();
	}

	@Transactional(readOnly = true)
	public Contenedor getContenedor(String id) {
		return contenedorRepository.findById(id).orElse(null);
	}

	/**
	 * Actualización diaria enviada por el sensor. Devuelve false si el contenedor no existe.
	 *
	 * @throws IllegalArgumentException si el nivel de llenado no es VERDE, NARANJA o ROJO
	 */
	@Transactional
	public boolean actualizarEstado(String id, int numEnvases, String nivelLlenado) {
		Contenedor contenedor = contenedorRepository.findById(id).orElse(null);

		if (contenedor == null) {
			return false;
		}

		NivelLlenado llenado = NivelLlenado.valueOf(nivelLlenado.toUpperCase());
		contenedor.addLectura(new LecturaContenedor(LocalDate.now(), numEnvases, llenado));
		contenedorRepository.save(contenedor);
		return true;
	}

	/** Uso/estado de un contenedor entre dos fechas. Devuelve null si el contenedor no existe. */
	@Transactional(readOnly = true)
	public List<LecturaContenedor> getEstadoContenedor(String id, LocalDate fechaInicio, LocalDate fechaFin) {
		Contenedor contenedor = contenedorRepository.findById(id).orElse(null);
		return contenedor == null ? null : contenedor.getLecturas(fechaInicio, fechaFin);
	}

	/** Contenedores de una zona (código postal) que tienen estado registrado en esa fecha. */
	@Transactional(readOnly = true)
	public List<Contenedor> getContenedoresZona(String codigoPostal, LocalDate fecha) {
		List<Contenedor> resultado = new ArrayList<>();

		for (Contenedor c : contenedorRepository.findByCodigoPostal(codigoPostal)) {
			if (c.getLectura(fecha) != null) {
				resultado.add(c);
			}
		}

		return resultado;
	}
}
