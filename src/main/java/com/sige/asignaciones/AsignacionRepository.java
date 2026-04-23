package com.sige.asignaciones;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AsignacionRepository
        extends JpaRepository<AsignacionSeccionPromotor, Integer> {

    List<AsignacionSeccionPromotor> findByPromotorIdPromotor(Integer idPromotor);

    List<AsignacionSeccionPromotor> findBySeccionIdSeccion(Integer idSeccion);

    boolean existsByPromotorIdPromotorAndSeccionIdSeccionAndActivo(
            Integer idPromotor, Integer idSeccion, boolean activo);
}