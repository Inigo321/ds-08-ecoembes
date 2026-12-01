package es.deusto.sd.plassb.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Notificación de asignación de contenedores enviada por el Servidor Ecoembes.
 */
public class NotificacionDTO {

	@Schema(description = "Día en el que la planta recibirá los contenedores", example = "2026-12-05")
	private LocalDate fecha;
	@Schema(description = "Número total de contenedores asignados", example = "2")
	private int numContenedores;
	@Schema(description = "Número total de envases", example = "2050")
	private int totalEnvases;
	@Schema(description = "Toneladas estimadas", example = "0.1025")
	private float toneladas;

	public NotificacionDTO() {
	}

	public NotificacionDTO(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas) {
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
