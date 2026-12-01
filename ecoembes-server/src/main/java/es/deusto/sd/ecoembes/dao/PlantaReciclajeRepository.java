package es.deusto.sd.ecoembes.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import es.deusto.sd.ecoembes.entity.PlantaReciclaje;

/**
 * DAO (patrón DAO) para la persistencia de la entidad PlantaReciclaje.
 */
@Repository
public interface PlantaReciclajeRepository extends JpaRepository<PlantaReciclaje, String> {
}
