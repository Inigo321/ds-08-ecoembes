package es.deusto.sd.ecoembes.external;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.LocalDate;

/**
 * Service Gateway para el servicio externo de ContSocket Ltd. (Sockets).
 *
 * Protocolo (mensajes de texto enviados con writeUTF / readUTF, campos separados por ';'):
 * <ul>
 * <li>CAPACIDAD;fecha &rarr; OK;toneladas | ERROR;SIN_DATOS</li>
 * <li>NOTIFICACION;fecha;numContenedores;totalEnvases;toneladas &rarr; OK;capacidadRestante |
 * ERROR;SIN_DATOS | ERROR;CAPACIDAD_INSUFICIENTE</li>
 * </ul>
 */
public class ContSocketServiceGateway implements IPlantaServiceGateway {

	private static final String SEPARADOR = ";";
	private static final int TIMEOUT_MS = 5000;

	private final String host;
	private final int puerto;

	public ContSocketServiceGateway(String host, int puerto) {
		this.host = host;
		this.puerto = puerto;
	}

	@Override
	public Float getCapacidad(LocalDate fecha) {
		String[] respuesta = enviar("CAPACIDAD" + SEPARADOR + fecha);

		if (esOk(respuesta)) {
			return Float.parseFloat(respuesta[1]);
		}

		return null; // ContSocket no tiene información para esa fecha
	}

	@Override
	public boolean notificarAsignacion(LocalDate fecha, int numContenedores, int totalEnvases, float toneladas) {
		String mensaje = String.join(SEPARADOR, "NOTIFICACION", fecha.toString(),
				String.valueOf(numContenedores), String.valueOf(totalEnvases), String.valueOf(toneladas));
		return esOk(enviar(mensaje));
	}

	private boolean esOk(String[] respuesta) {
		return respuesta.length > 0 && "OK".equals(respuesta[0]);
	}

	/** Abre una conexión, envía un mensaje y devuelve la respuesta separada en campos. */
	private String[] enviar(String mensaje) {
		try (Socket socket = new Socket(host, puerto);
				DataOutputStream out = new DataOutputStream(socket.getOutputStream());
				DataInputStream in = new DataInputStream(socket.getInputStream())) {
			socket.setSoTimeout(TIMEOUT_MS);
			out.writeUTF(mensaje);
			out.flush();
			return in.readUTF().split(SEPARADOR);
		} catch (IOException | NumberFormatException e) {
			throw new ServicioExternoException("No se puede contactar con ContSocket", e);
		}
	}
}
