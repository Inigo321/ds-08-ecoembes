package es.deusto.sd.contsocket;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica de la planta ContSocket Ltd. con persistencia en memoria:
 * capacidad disponible (toneladas) por día y notificaciones recibidas.
 * Los métodos son synchronized porque varios clientes pueden conectarse a la vez.
 */
public class ContSocketService {

	/** La planta informa de su capacidad con 10 días de antelación. */
	public static final int DIAS_ANTELACION = 10;

	private final Map<LocalDate, Float> capacidades = new HashMap<>();
	private final List<String> notificaciones = new ArrayList<>();

	public ContSocketService(float capacidadPorDefecto) {
		LocalDate hoy = LocalDate.now();

		for (int i = 0; i <= DIAS_ANTELACION; i++) {
			capacidades.put(hoy.plusDays(i), capacidadPorDefecto + (i % 2) * 5.0f);
		}
	}

	/** Capacidad disponible para un día, o null si no hay información. */
	public synchronized Float getCapacidad(LocalDate fecha) {
		return capacidades.get(fecha);
	}

	/**
	 * Registra una notificación y descuenta las toneladas de la capacidad del día.
	 *
	 * @return la capacidad restante, o null si no hay información para esa fecha
	 * @throws IllegalStateException si no hay capacidad suficiente
	 */
	public synchronized Float recibirNotificacion(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas) {
		Float capacidad = capacidades.get(fecha);

		if (capacidad == null) {
			return null;
		}

		if (toneladas > capacidad) {
			throw new IllegalStateException("Capacidad insuficiente");
		}

		float restante = capacidad - toneladas;
		capacidades.put(fecha, restante);
		notificaciones.add(fecha + ": " + numContenedores + " contenedores, " + totalEnvases + " envases, " + toneladas + " t");

		return restante;
	}

	public synchronized List<String> getNotificaciones() {
		return new ArrayList<>(notificaciones);
	}
}
