package es.deusto.sd.ecoembes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Planta de reciclaje (PlasSB Ltd., ContSocket Ltd., ...).
 * La capacidad diaria ya no se guarda aquí: se consulta al servicio externo de
 * la planta a través de su Service Gateway.
 */
@Entity
@Table(name = "planta_reciclaje")
public class PlantaReciclaje {

	@Id
	private String id;

	@Column(nullable = false)
	private String nombre;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TipoPlanta tipo;

	protected PlantaReciclaje() {
		// Constructor requerido por JPA
	}

	public PlantaReciclaje(String id, String nombre, TipoPlanta tipo) {
		this.id = id;
		this.nombre = nombre;
		this.tipo = tipo;
	}

	public String getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public TipoPlanta getTipo() {
		return tipo;
	}
}
