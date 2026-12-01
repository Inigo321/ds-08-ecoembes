package es.deusto.sd.contsocket;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Properties;

/**
 * Servicio externo de la planta de reciclaje ContSocket Ltd. basado en Sockets.
 * Lee el puerto del fichero config.properties y atiende cada conexión en un hilo.
 */
public class ContSocketServer {

	private static final String FICHERO_CONFIG = "config.properties";

	public static void main(String[] args) {
		Properties config = cargarConfiguracion();
		int puerto = Integer.parseInt(config.getProperty("contsocket.port", "9090"));
		float capacidadPorDefecto = Float.parseFloat(config.getProperty("contsocket.capacidad-por-defecto", "15.0"));

		ContSocketService service = new ContSocketService(capacidadPorDefecto);

		try (ServerSocket serverSocket = new ServerSocket(puerto)) {
			System.out.println("[ContSocket] Servidor escuchando en el puerto " + puerto);

			while (true) {
				Socket cliente = serverSocket.accept();
				new Thread(new ClienteHandler(cliente, service)).start();
			}
		} catch (IOException e) {
			System.err.println("[ContSocket] Error en el servidor: " + e.getMessage());
		}
	}

	private static Properties cargarConfiguracion() {
		Properties config = new Properties();

		try (InputStream in = ContSocketServer.class.getClassLoader().getResourceAsStream(FICHERO_CONFIG)) {
			if (in != null) {
				config.load(in);
			} else {
				System.err.println("[ContSocket] No se encuentra " + FICHERO_CONFIG + ", se usan valores por defecto");
			}
		} catch (IOException e) {
			System.err.println("[ContSocket] Error leyendo " + FICHERO_CONFIG + ": " + e.getMessage());
		}

		return config;
	}
}
