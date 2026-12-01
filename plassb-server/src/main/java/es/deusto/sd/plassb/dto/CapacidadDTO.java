package es.deusto.sd.plassb.dto;

import java.time.LocalDate;

/**
 * Capacidad disponible (toneladas) de la planta PlasSB para un día.
 */
public class CapacidadDTO {

	private LocalDate fecha;
	private float capacidad;

	public CapacidadDTO() {
	}

	public CapacidadDTO(LocalDate fecha, float capacidad) {
		this.fecha = fecha;
		this.capacidad = capacidad;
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
