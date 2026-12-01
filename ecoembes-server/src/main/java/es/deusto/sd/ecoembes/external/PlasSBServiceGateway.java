package es.deusto.sd.ecoembes.external;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Service Gateway para el servicio externo de PlasSB Ltd. (API REST - Spring Boot).
 */
public class PlasSBServiceGateway implements IPlantaServiceGateway {

	private final RestClient restClient;

	public PlasSBServiceGateway(RestClient restClient) {
		this.restClient = restClient;
	}

	@Override
	public Float getCapacidad(LocalDate fecha) {
		try {
			PlasSBCapacidadDTO respuesta = restClient.get()
					.uri("/capacidad?fecha={fecha}", fecha.toString())
					.retrieve()
					.body(PlasSBCapacidadDTO.class);
			return respuesta == null ? null : respuesta.getCapacidad();
		} catch (HttpClientErrorException.NotFound e) {
			return null; // PlasSB no tiene información para esa fecha
		} catch (RestClientException e) {
			throw new ServicioExternoException("No se puede contactar con PlasSB", e);
		}
	}

	@Override
	public boolean notificarAsignacion(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas) {
		try {
			restClient.post()
					.uri("/notificaciones")
					.contentType(MediaType.APPLICATION_JSON)
					.body(new PlasSBNotificacionDTO(fecha, numContenedores, totalEnvases, toneladas))
					.retrieve()
					.toBodilessEntity();
			return true;
		} catch (HttpClientErrorException e) {
			int codigo = e.getStatusCode().value();
			if (codigo == HttpStatus.CONFLICT.value() || codigo == HttpStatus.NOT_FOUND.value()) {
				return false; // capacidad insuficiente o sin información para esa fecha
			}
			throw new ServicioExternoException("PlasSB ha rechazado la notificación", e);
		} catch (RestClientException e) {
			throw new ServicioExternoException("No se puede contactar con PlasSB", e);
		}
	}
}
