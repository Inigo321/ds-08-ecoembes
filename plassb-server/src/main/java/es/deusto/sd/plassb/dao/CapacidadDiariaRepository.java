package es.deusto.sd.plassb.dao;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import es.deusto.sd.plassb.entity.CapacidadDiaria;

/**
 * DAO (patrón DAO) para la persistencia de la capacidad diaria de la planta.
 */
@Repository
public interface CapacidadDiariaRepository extends JpaRepository<CapacidadDiaria, LocalDate> {
}
