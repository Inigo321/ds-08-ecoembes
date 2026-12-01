package es.deusto.sd.ecoembes.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Contenedor de recogida selectiva equipado con un sensor.
 * Guarda el historial de lecturas diarias (una por día).
 */
@Entity
@Table(name = "contenedor")
public class Contenedor {

	@Id
	private String id;

	@Column(nullable = false)
	private String direccion;

	@Column(nullable = false)
	private String codigoPostal;

	private int capacidad; // número máximo de envases

	@OneToMany(mappedBy = "contenedor", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@Fetch(FetchMode.SELECT)
	@OrderBy("fecha ASC")
	private List<LecturaContenedor> lecturas = new ArrayList<>();

	protected Contenedor() {
		// Constructor requerido por JPA
	}

	public Contenedor(String id, String direccion, String codigoPostal, int capacidad) {
		this.id = id;
		this.direccion = direccion;
		this.codigoPostal = codigoPostal;
		this.capacidad = capacidad;
	}

	public String getId() {
		return id;
	}

	public String getDireccion() {
		return direccion;
	}

	public String getCodigoPostal() {
		return codigoPostal;
	}

	public int getCapacidad() {
		return capacidad;
	}

	public List<LecturaContenedor> getLecturas() {
		return lecturas;
	}

	/** Añade una lectura. Si ya había una lectura para ese día, la sustituye. */
	public void addLectura(LecturaContenedor lectura) {
		lecturas.removeIf(l -> l.getFecha().equals(lectura.getFecha()));
		lectura.setContenedor(this);
		lecturas.add(lectura);
		lecturas.sort((a, b) -> a.getFecha().compareTo(b.getFecha()));
	}

	/** Última lectura recibida (estado actual del contenedor). */
	public LecturaContenedor getUltimaLectura() {
		return lecturas.isEmpty() ? null : lecturas.get(lecturas.size() - 1);
	}

	/** Estado del contenedor en una fecha: la última lectura recibida hasta ese día. */
	public LecturaContenedor getLectura(LocalDate fecha) {
		LecturaContenedor resultado = null;
		for (LecturaContenedor l : lecturas) {
			if (!l.getFecha().isAfter(fecha)) {
				resultado = l;
			}
		}
		return resultado;
	}

	/** Lecturas recibidas entre dos fechas (ambas incluidas). */
	public List<LecturaContenedor> getLecturas(LocalDate fechaInicio, LocalDate fechaFin) {
		List<LecturaContenedor> resultado = new ArrayList<>();
		for (LecturaContenedor l : lecturas) {
			if (!l.getFecha().isBefore(fechaInicio) && !l.getFecha().isAfter(fechaFin)) {
				resultado.add(l);
			}
		}
		return resultado;
	}
}
