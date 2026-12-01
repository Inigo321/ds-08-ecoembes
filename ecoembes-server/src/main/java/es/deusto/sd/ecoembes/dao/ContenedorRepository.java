package es.deusto.sd.ecoembes.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import es.deusto.sd.ecoembes.entity.Contenedor;

/**
 * DAO (patrón DAO) para la persistencia de la entidad Contenedor.
 */
@Repository
public interface ContenedorRepository extends JpaRepository<Contenedor, String> {

	/** Contenedores de una zona (código postal). */
	List<Contenedor> findByCodigoPostal(String codigoPostal);
}
