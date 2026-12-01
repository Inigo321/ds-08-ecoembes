package es.deusto.sd.ecoembes.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Lectura diaria que el sensor de un contenedor envía al Servidor Ecoembes.
 */
@Entity
@Table(name = "lectura_contenedor")
public class LecturaContenedor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate fecha;

	private int numEnvases;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private NivelLlenado llenado;

	@ManyToOne
	@JoinColumn(name = "contenedor_id", nullable = false)
	private Contenedor contenedor;

	protected LecturaContenedor() {
		// Constructor requerido por JPA
	}

	public LecturaContenedor(LocalDate fecha, int numEnvases, NivelLlenado llenado) {
		this.fecha = fecha;
		this.numEnvases = numEnvases;
		this.llenado = llenado;
	}

	public Long getId() {
		return id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public int getNumEnvases() {
		return numEnvases;
	}

	public NivelLlenado getLlenado() {
		return llenado;
	}

	public Contenedor getContenedor() {
		return contenedor;
	}

	void setContenedor(Contenedor contenedor) {
		this.contenedor = contenedor;
	}
}
