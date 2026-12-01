package es.deusto.sd.ecoembes.external;

import java.time.LocalDate;

/**
 * Interfaz del patrón Service Gateway para comunicarse con el servicio externo
 * de una planta de reciclaje. Los AppService solo conocen esta interfaz, por lo
 * que son agnósticos a la tecnología concreta (REST, Sockets, ...).
 */
public interface IPlantaServiceGateway {

	/**
	 * Consulta la capacidad disponible (toneladas) de la planta para un día.
	 *
	 * @return la capacidad, o null si la planta no tiene información para esa fecha
	 * @throws ServicioExternoException si no se puede comunicar con el servicio externo
	 */
	Float getCapacidad(LocalDate fecha);

	/**
	 * Notifica a la planta una asignación de contenedores. La planta descuenta las
	 * toneladas de su capacidad disponible para ese día.
	 *
	 * @return true si la planta acepta la notificación; false si la rechaza
	 *         (sin información para esa fecha o capacidad insuficiente)
	 * @throws ServicioExternoException si no se puede comunicar con el servicio externo
	 */
	boolean notificarAsignacion(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas);
}
