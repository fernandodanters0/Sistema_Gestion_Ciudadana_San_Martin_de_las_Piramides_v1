package com.sige.actividades;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActividadRepository
        extends JpaRepository<SeguimientoActividad, Integer> {

    List<SeguimientoActividad> findByPromotorIdPromotor(Integer idPromotor);

    List<SeguimientoActividad> findByCiudadanoIdCiudadano(Integer idCiudadano);

    List<SeguimientoActividad> findByIdResultadoActividad(Integer idResultado);

    long countByPromotorIdPromotorAndIdResultadoActividad(
            Integer idPromotor, Integer idResultado);
}