package es.deusto.sd.plassb.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.deusto.sd.plassb.dto.CapacidadDTO;
import es.deusto.sd.plassb.dto.NotificacionDTO;
import es.deusto.sd.plassb.entity.CapacidadDiaria;
import es.deusto.sd.plassb.entity.Notificacion;
import es.deusto.sd.plassb.service.PlasSBService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Fachada remota (API REST) del servicio externo de la planta PlasSB Ltd.
 */
@RestController
@Tag(name = "PlasSB", description = "Capacidad de la planta y notificaciones de asignación")
public class PlasSBController {

	private final PlasSBService plasSBService;

	public PlasSBController(PlasSBService plasSBService) {
		this.plasSBService = plasSBService;
	}

	@Operation(summary = "getCapacidad", description = "Capacidad disponible (toneladas) de la planta para un día.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK: capacidad disponible"),
			@ApiResponse(responseCode = "404", description = "Not Found: no hay información para esa fecha") })
	@GetMapping("/capacidad")
	public ResponseEntity<CapacidadDTO> getCapacidad(
			@Parameter(description = "Fecha (yyyy-MM-dd)", required = true) @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
		CapacidadDiaria capacidad = plasSBService.getCapacidad(fecha);

		if (capacidad == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

		return new ResponseEntity<>(new CapacidadDTO(fecha, capacidad.getCapacidadDisponible()), HttpStatus.OK);
	}

	@Operation(summary = "setCapacidad", description = "La planta indica su capacidad total (toneladas) para un día (máximo 10 días de antelación).")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "OK: capacidad guardada, se devuelve la capacidad disponible"),
			@ApiResponse(responseCode = "400", description = "Bad Request: toneladas negativas o fecha fuera de plazo") })
	@PutMapping("/capacidad")
	public ResponseEntity<CapacidadDTO> setCapacidad(
			@Parameter(description = "Fecha (yyyy-MM-dd)", required = true) @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@Parameter(description = "Capacidad total en toneladas", required = true) @RequestParam("toneladas") float toneladas) {
		try {
			CapacidadDiaria capacidad = plasSBService.setCapacidad(fecha, toneladas);
			return new ResponseEntity<>(new CapacidadDTO(fecha, capacidad.getCapacidadDisponible()), HttpStatus.OK);
		} catch (IllegalArgumentException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "recibirNotificacion", description = "Notificación del Servidor Ecoembes con el número de contenedores y envases asignados. Se descuenta la capacidad del día.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Created: notificación registrada"),
			@ApiResponse(responseCode = "400", description = "Bad Request: datos no válidos"),
			@ApiResponse(responseCode = "404", description = "Not Found: no hay información de capacidad para esa fecha"),
			@ApiResponse(responseCode = "409", description = "Conflict: capacidad insuficiente") })
	@PostMapping("/notificaciones")
	public ResponseEntity<NotificacionDTO> recibirNotificacion(@RequestBody NotificacionDTO dto) {
		try {
			Notificacion n = plasSBService.recibirNotificacion(dto.getFecha(), dto.getNumContenedores(),
					dto.getTotalEnvases(), dto.getToneladas());
			return new ResponseEntity<>(notificacionToDTO(n), HttpStatus.CREATED);
		} catch (IllegalArgumentException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		} catch (NoSuchElementException e) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} catch (IllegalStateException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@Operation(summary = "getNotificaciones", description = "Notificaciones recibidas (todas, o las de un día si se indica la fecha).")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "OK: lista de notificaciones") })
	@GetMapping("/notificaciones")
	public ResponseEntity<List<NotificacionDTO>> getNotificaciones(
			@Parameter(description = "Fecha (yyyy-MM-dd), opcional") @RequestParam(value = "fecha", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
		List<NotificacionDTO> dtos = new ArrayList<>();

		for (Notificacion n : plasSBService.getNotificaciones(fecha)) {
			dtos.add(notificacionToDTO(n));
		}

		return new ResponseEntity<>(dtos, HttpStatus.OK);
	}

	private NotificacionDTO notificacionToDTO(Notificacion n) {
		return new NotificacionDTO(n.getFecha(), n.getNumContenedores(), n.getTotalEnvases(), n.getToneladas());
	}
}
