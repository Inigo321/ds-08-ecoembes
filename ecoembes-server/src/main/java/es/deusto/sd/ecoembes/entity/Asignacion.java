package es.deusto.sd.ecoembes.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Asignación de uno o más contenedores a una planta de reciclaje para un día.
 * Guarda el empleado que la realizó y el momento en que se hizo (auditoría).
 */
@Entity
@Table(name = "asignacion")
public class Asignacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate fecha;

	@ManyToOne(optional = false)
	@JoinColumn(name = "planta_id")
	private PlantaReciclaje planta;

	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(FetchMode.SELECT)
	@JoinTable(name = "asignacion_contenedor",
			joinColumns = @JoinColumn(name = "asignacion_id"),
			inverseJoinColumns = @JoinColumn(name = "contenedor_id"))
	private List<Contenedor> contenedores = new ArrayList<>();

	private int totalEnvases;

	private float totalToneladas;

	@ManyToOne(optional = false)
	@JoinColumn(name = "empleado_email")
	private Empleado empleado;

	@Column(nullable = false)
	private LocalDateTime fechaRegistro;

	protected Asignacion() {
		// Constructor requerido por JPA
	}

	public Asignacion(LocalDate fecha, PlantaReciclaje planta, List<Contenedor> contenedores,
			int totalEnvases, float totalToneladas, Empleado empleado) {
		this.fecha = fecha;
		this.planta = planta;
		this.contenedores = new ArrayList<>(contenedores);
		this.totalEnvases = totalEnvases;
		this.totalToneladas = totalToneladas;
		this.empleado = empleado;
		this.fechaRegistro = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public PlantaReciclaje getPlanta() {
		return planta;
	}

	public List<Contenedor> getContenedores() {
		return contenedores;
	}

	public int getTotalEnvases() {
		return totalEnvases;
	}

	public float getTotalToneladas() {
		return totalToneladas;
	}

	public Empleado getEmpleado() {
		return empleado;
	}

	public LocalDateTime getFechaRegistro() {
		return fechaRegistro;
	}
}
