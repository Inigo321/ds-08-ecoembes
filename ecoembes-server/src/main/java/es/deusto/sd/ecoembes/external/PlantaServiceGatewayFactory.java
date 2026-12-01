package es.deusto.sd.ecoembes.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import es.deusto.sd.ecoembes.entity.PlantaReciclaje;

/**
 * Factoría (patrón Factory) que crea el Service Gateway adecuado para cada planta.
 * Es el único sitio donde se decide el tipo concreto de servicio externo; las
 * direcciones y puertos se leen del fichero application.properties.
 * Para añadir una planta nueva basta con crear su gateway y añadir un caso aquí.
 */
@Component
public class PlantaServiceGatewayFactory {

	private final RestClient.Builder restClientBuilder;
	private final String plasSBUrl;
	private final String contSocketHost;
	private final int contSocketPuerto;

	public PlantaServiceGatewayFactory(RestClient.Builder restClientBuilder,
			@Value("${plassb.url}") String plasSBUrl,
			@Value("${contsocket.host}") String contSocketHost,
			@Value("${contsocket.port}") int contSocketPuerto) {
		this.restClientBuilder = restClientBuilder;
		this.plasSBUrl = plasSBUrl;
		this.contSocketHost = contSocketHost;
		this.contSocketPuerto = contSocketPuerto;
	}

	public IPlantaServiceGateway crearGateway(PlantaReciclaje planta) {
		switch (planta.getTipo()) {
		case PLASSB:
			return new PlasSBServiceGateway(restClientBuilder.clone().baseUrl(plasSBUrl).build());
		case CONTSOCKET:
			return new ContSocketServiceGateway(contSocketHost, contSocketPuerto);
		default:
			throw new IllegalArgumentException("Tipo de planta no soportado: " + planta.getTipo());
		}
	}
}
