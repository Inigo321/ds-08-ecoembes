package es.deusto.sd.ecoembes.external;

import java.time.LocalDate;

/**
 * Respuesta del servicio externo PlasSB al consultar la capacidad de un día.
 */
public class PlasSBCapacidadDTO {

	private LocalDate fecha;
	private float capacidad;

	public PlasSBCapacidadDTO() {
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public float getCapacidad() {
		return capacidad;
	}

	public void setCapacidad(float capacidad) {
		this.capacidad = capacidad;
	}
}
