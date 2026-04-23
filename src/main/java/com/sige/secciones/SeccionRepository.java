package com.sige.secciones;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeccionRepository extends JpaRepository<Seccion, Integer> {

    List<Seccion> findByOrganizacionIdOrganizacion(Integer idOrganizacion);

    long countByOrganizacionIdOrganizacion(Integer idOrganizacion);
}