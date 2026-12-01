package es.deusto.sd.plassb.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Notificación recibida desde el Servidor Ecoembes con los contenedores
 * asignados a la planta para un día.
 */
@Entity
@Table(name = "notificacion")
public class Notificacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate fecha;

	private int numContenedores;

	private int totalEnvases;

	private float toneladas;

	@Column(nullable = false)
	private LocalDateTime fechaRecepcion;

	protected Notificacion() {
		// Constructor requerido por JPA
	}

	public Notificacion(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas) {
		this.fecha = fecha;
		this.numContenedores = numContenedores;
		this.totalEnvases = totalEnvases;
		this.toneladas = toneladas;
		this.fechaRecepcion = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public int getNumContenedores() {
		return numContenedores;
	}

	public int getTotalEnvases() {
		return totalEnvases;
	}

	public float getToneladas() {
		return toneladas;
	}

	public LocalDateTime getFechaRecepcion() {
		return fechaRecepcion;
	}
}
