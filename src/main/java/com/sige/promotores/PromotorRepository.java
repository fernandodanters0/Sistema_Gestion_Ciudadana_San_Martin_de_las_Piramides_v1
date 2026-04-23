package com.sige.promotores;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotorRepository extends JpaRepository<Promotor, Integer> {

    List<Promotor> findByOrganizacionIdOrganizacion(Integer idOrganizacion);

    List<Promotor> findByOrganizacionIdOrganizacionAndIdEstatus(
            Integer idOrganizacion, Integer idEstatus);

    long countByOrganizacionIdOrganizacion(Integer idOrganizacion);

    long countByOrganizacionIdOrganizacionAndIdEstatus(
            Integer idOrganizacion, Integer idEstatus);
}