package es.deusto.sd.plassb.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.deusto.sd.plassb.dao.CapacidadDiariaRepository;
import es.deusto.sd.plassb.dao.NotificacionRepository;
import es.deusto.sd.plassb.entity.CapacidadDiaria;
import es.deusto.sd.plassb.entity.Notificacion;

/**
 * AppService de la planta PlasSB: gestiona su capacidad diaria y las
 * notificaciones de asignación que recibe del Servidor Ecoembes.
 */
@Service
public class PlasSBService {

	private static final Logger log = LoggerFactory.getLogger(PlasSBService.class);

	/** La planta informa de su capacidad con 10 días de antelación. */
	public static final int DIAS_ANTELACION = 10;

	private final CapacidadDiariaRepository capacidadRepository;
	private final NotificacionRepository notificacionRepository;
	private final float capacidadPorDefecto;

	public PlasSBService(CapacidadDiariaRepository capacidadRepository, NotificacionRepository notificacionRepository,
			@Value("${plassb.capacidad-por-defecto}") float capacidadPorDefecto) {
		this.capacidadRepository = capacidadRepository;
		this.notificacionRepository = notificacionRepository;
		this.capacidadPorDefecto = capacidadPorDefecto;
	}

	/** Al arrancar, rellena la capacidad de hoy y de los próximos 10 días que aún no existan en la BD. */
	@EventListener(ApplicationReadyEvent.class)
	@Transactional
	public void inicializarCapacidades() {
		LocalDate hoy = LocalDate.now();

		for (int i = 0; i <= DIAS_ANTELACION; i++) {
			LocalDate fecha = hoy.plusDays(i);

			if (!capacidadRepository.existsById(fecha)) {
				capacidadRepository.save(new CapacidadDiaria(fecha, capacidadPorDefecto + (i % 3) * 2.5f));
			}
		}

		log.info("Capacidades de PlasSB disponibles hasta el {}", hoy.plusDays(DIAS_ANTELACION));
	}

	/** Capacidad del día, o null si la planta no tiene información para esa fecha. */
	@Transactional(readOnly = true)
	public CapacidadDiaria getCapacidad(LocalDate fecha) {
		return capacidadRepository.findById(fecha).orElse(null);
	}

	/**
	 * La planta indica (o modifica) su capacidad total para un día.
	 *
	 * @throws IllegalArgumentException si las toneladas son negativas o la fecha está fuera
	 *                                  del periodo de 10 días de antelación
	 */
	@Transactional
	public CapacidadDiaria setCapacidad(LocalDate fecha, float toneladas) {
		LocalDate hoy = LocalDate.now();

		if (toneladas < 0 || fecha.isBefore(hoy) || fecha.isAfter(hoy.plusDays(DIAS_ANTELACION))) {
			throw new IllegalArgumentException("Capacidad o fecha no válidas");
		}

		CapacidadDiaria capacidad = capacidadRepository.findById(fecha).orElse(null);

		if (capacidad == null) {
			capacidad = new CapacidadDiaria(fecha, toneladas);
		} else {
			capacidad.setCapacidadTotal(toneladas);
		}

		return capacidadRepository.save(capacidad);
	}

	/**
	 * Registra una notificación de asignación y descuenta las toneladas de la capacidad del día.
	 *
	 * @throws IllegalArgumentException si los datos de la notificación no son válidos
	 * @throws NoSuchElementException   si no hay información de capacidad para esa fecha
	 * @throws IllegalStateException    si no hay capacidad suficiente
	 */
	@Transactional
	public Notificacion recibirNotificacion(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas) {
		if (fecha == null || numContenedores <= 0 || totalEnvases < 0 || toneladas < 0) {
			throw new IllegalArgumentException("Datos de la notificación no válidos");
		}

		CapacidadDiaria capacidad = capacidadRepository.findById(fecha)
				.orElseThrow(() -> new NoSuchElementException("No hay capacidad para " + fecha));

		if (!capacidad.reservar(toneladas)) {
			throw new IllegalStateException("Capacidad insuficiente para " + fecha);
		}

		capacidadRepository.save(capacidad);
		Notificacion notificacion = notificacionRepository.save(new Notificacion(fecha, numContenedores, totalEnvases, toneladas));

		log.info("Notificación recibida: {} contenedores, {} envases ({} t) para el día {}",
				numContenedores, totalEnvases, toneladas, fecha);

		return notificacion;
	}

	/** Notificaciones recibidas (todas, o solo las de un día si se indica la fecha). */
	@Transactional(readOnly = true)
	public List<Notificacion> getNotificaciones(LocalDate fecha) {
		return fecha == null ? notificacionRepository.findAll() : notificacionRepository.findByFecha(fecha);
	}
}
