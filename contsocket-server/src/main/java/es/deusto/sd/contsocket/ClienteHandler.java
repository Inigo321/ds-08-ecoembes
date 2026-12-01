package es.deusto.sd.contsocket;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Atiende la petición de un cliente (el Service Gateway del Servidor Ecoembes).
 *
 * Protocolo (mensajes de texto con writeUTF / readUTF, campos separados por ';'):
 * <ul>
 * <li>CAPACIDAD;fecha &rarr; OK;toneladas | ERROR;SIN_DATOS</li>
 * <li>NOTIFICACION;fecha;numContenedores;totalEnvases;toneladas &rarr; OK;capacidadRestante |
 * ERROR;SIN_DATOS | ERROR;CAPACIDAD_INSUFICIENTE</li>
 * <li>Cualquier otro mensaje &rarr; ERROR;PETICION_NO_VALIDA</li>
 * </ul>
 */
public class ClienteHandler implements Runnable {

	private static final String SEPARADOR = ";";

	private final Socket socket;
	private final ContSocketService service;

	public ClienteHandler(Socket socket, ContSocketService service) {
		this.socket = socket;
		this.service = service;
	}

	@Override
	public void run() {
		try (Socket s = socket;
				DataInputStream in = new DataInputStream(s.getInputStream());
				DataOutputStream out = new DataOutputStream(s.getOutputStream())) {
			String peticion = in.readUTF();
			String respuesta = procesar(peticion);
			System.out.println("[ContSocket] " + peticion + " -> " + respuesta);
			out.writeUTF(respuesta);
			out.flush();
		} catch (IOException e) {
			System.err.println("[ContSocket] Error con el cliente: " + e.getMessage());
		}
	}

	String procesar(String peticion) {
		String[] campos = peticion.split(SEPARADOR);

		try {
			if (campos.length == 2 && "CAPACIDAD".equals(campos[0])) {
				Float capacidad = service.getCapacidad(LocalDate.parse(campos[1]));
				return capacidad == null ? "ERROR;SIN_DATOS" : "OK;" + capacidad;
			}

			if (campos.length == 5 && "NOTIFICACION".equals(campos[0])) {
				LocalDate fecha = LocalDate.parse(campos[1]);
				int numContenedores = Integer.parseInt(campos[2]);
				int totalEnvases = Integer.parseInt(campos[3]);
				float toneladas = Float.parseFloat(campos[4]);

				if (numContenedores <= 0 || totalEnvases < 0 || toneladas < 0) {
					return "ERROR;PETICION_NO_VALIDA";
				}

				try {
					Float restante = service.recibirNotificacion(fecha, numContenedores, totalEnvases, toneladas);
					return restante == null ? "ERROR;SIN_DATOS" : "OK;" + restante;
				} catch (IllegalStateException e) {
					return "ERROR;CAPACIDAD_INSUFICIENTE";
				}
			}
		} catch (DateTimeParseException | NumberFormatException e) {
			// se responde como petición no válida
		}

		return "ERROR;PETICION_NO_VALIDA";
	}
}
