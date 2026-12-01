package es.deusto.sd.ecoembes.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import es.deusto.sd.ecoembes.dao.EmpleadoRepository;
import es.deusto.sd.ecoembes.entity.Empleado;

/**
 * AppService de autenticación (login / logout) del personal de Ecoembes.
 */
@Service
public class AuthService {

	private final EmpleadoRepository empleadoRepository;

	// Estado del servidor (patrón State Management): token activo -> empleado autenticado.
	// Se mantiene en memoria para reducir los accesos a la base de datos.
	private final Map<String, Empleado> tokensActivos = new ConcurrentHashMap<>();

	public AuthService(EmpleadoRepository empleadoRepository) {
		this.empleadoRepository = empleadoRepository;
	}

	/** Comprueba las credenciales en la BD y, si son correctas, genera y guarda un token (timestamp). */
	public Optional<String> login(String email, String contrasena) {
		if (email == null || contrasena == null) {
			return Optional.empty();
		}

		Optional<Empleado> empleado = empleadoRepository.findById(email);

		if (empleado.isPresent() && empleado.get().comprobarContrasena(contrasena)) {
			String token = String.valueOf(System.currentTimeMillis());
			tokensActivos.put(token, empleado.get());
			return Optional.of(token);
		}

		return Optional.empty();
	}

	/** Elimina el token del estado del servidor. Devuelve false si el token no estaba activo. */
	public boolean logout(String token) {
		return token != null && tokensActivos.remove(token) != null;
	}

	/** Devuelve el empleado asociado a un token activo, o null si el token no es válido. */
	public Empleado getEmpleado(String token) {
		return token == null ? null : tokensActivos.get(token);
	}
}
