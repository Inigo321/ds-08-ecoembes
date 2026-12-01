package es.deusto.sd.plassb.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Capacidad de reciclaje (toneladas) de la planta PlasSB para un día.
 */
@Entity
@Table(name = "capacidad_diaria")
public class CapacidadDiaria {

	@Id
	private LocalDate fecha;

	private float capacidadTotal;

	private float capacidadDisponible;

	protected CapacidadDiaria() {
		// Constructor requerido por JPA
	}

	public CapacidadDiaria(LocalDate fecha, float capacidadTotal) {
		this.fecha = fecha;
		this.capacidadTotal = capacidadTotal;
		this.capacidadDisponible = capacidadTotal;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public float getCapacidadTotal() {
		return capacidadTotal;
	}

	public float getCapacidadDisponible() {
		return capacidadDisponible;
	}

	/** Cambia la capacidad total del día manteniendo lo que ya está ocupado. */
	public void setCapacidadTotal(float capacidadTotal) {
		float ocupada = this.capacidadTotal - this.capacidadDisponible;
		this.capacidadTotal = capacidadTotal;
		this.capacidadDisponible = Math.max(0, capacidadTotal - ocupada);
	}

	/** Descuenta toneladas de la capacidad disponible. Devuelve false si no hay suficiente. */
	public boolean reservar(float toneladas) {
		if (toneladas > capacidadDisponible) {
			return false;
		}
		capacidadDisponible -= toneladas;
		return true;
	}
}
