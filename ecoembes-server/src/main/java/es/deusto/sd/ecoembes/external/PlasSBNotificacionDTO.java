package es.deusto.sd.ecoembes.external;

import java.time.LocalDate;

/**
 * Notificación que el Servidor Ecoembes envía al servicio externo PlasSB tras una asignación.
 */
public class PlasSBNotificacionDTO {

	private LocalDate fecha;
	private int numContenedores;
	private int totalEnvases;
	private float toneladas;

	public PlasSBNotificacionDTO() {
	}

	public PlasSBNotificacionDTO(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas) {
		this.fecha = fecha;
		this.numContenedores = numContenedores;
		this.totalEnvases = totalEnvases;
		this.toneladas = toneladas;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public int getNumContenedores() {
		return numContenedores;
	}

	public void setNumContenedores(int numContenedores) {
		this.numContenedores = numContenedores;
	}

	public int getTotalEnvases() {
		return totalEnvases;
	}

	public void setTotalEnvases(int totalEnvases) {
		this.totalEnvases = totalEnvases;
	}

	public float getToneladas() {
		return toneladas;
	}

	public void setToneladas(float toneladas) {
		this.toneladas = toneladas;
	}
}
