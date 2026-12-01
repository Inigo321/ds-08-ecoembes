package es.deusto.sd.plassb.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import es.deusto.sd.plassb.entity.Notificacion;

/**
 * DAO (patrón DAO) para la persistencia de las notificaciones recibidas.
 */
@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

	List<Notificacion> findByFecha(LocalDate fecha);
}
