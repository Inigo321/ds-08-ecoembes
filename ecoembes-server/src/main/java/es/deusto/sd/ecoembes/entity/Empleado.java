package es.deusto.sd.ecoembes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Persona del personal de Ecoembes que utiliza el sistema.
 */
@Entity
@Table(name = "empleado")
public class Empleado {

	@Id
	private String email;

	@Column(nullable = false)
	private String nombre;

	@Column(nullable = false)
	private String contrasena;

	protected Empleado() {
		// Constructor requerido por JPA
	}

	public Empleado(String email, String nombre, String contrasena) {
		this.email = email;
		this.nombre = nombre;
		this.contrasena = contrasena;
	}

	public String getEmail() {
		return email;
	}

	public String getNombre() {
		return nombre;
	}

	public boolean comprobarContrasena(String contrasena) {
		return this.contrasena.equals(contrasena);
	}
}
