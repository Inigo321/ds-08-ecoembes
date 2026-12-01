package es.deusto.sd.ecoembes.entity;

/**
 * Tipo de servicio externo que expone cada planta de reciclaje.
 * La factoría de Service Gateways lo usa para crear el gateway adecuado.
 */
public enum TipoPlanta {
	PLASSB,     // servicio REST (Spring Boot)
	CONTSOCKET  // servicio basado en Sockets
}
