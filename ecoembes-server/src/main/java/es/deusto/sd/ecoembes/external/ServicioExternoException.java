package es.deusto.sd.ecoembes.external;

/**
 * Error de comunicación con el servicio externo de una planta de reciclaje.
 */
public class ServicioExternoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ServicioExternoException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}

	public ServicioExternoException(String mensaje) {
		super(mensaje);
	}
}
