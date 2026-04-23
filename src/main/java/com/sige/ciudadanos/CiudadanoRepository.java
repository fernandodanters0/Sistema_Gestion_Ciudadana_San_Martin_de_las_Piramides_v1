package com.sige.ciudadanos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CiudadanoRepository extends JpaRepository<Ciudadano, Integer> {

    // Métodos existentes...
    List<Ciudadano> findByOrganizacionIdOrganizacion(Integer idOrganizacion);

    @Query("""
        SELECT c FROM Ciudadano c
        WHERE c.organizacion.idOrganizacion = :idOrg
        AND (LOWER(c.nombre)          LIKE LOWER(CONCAT('%', :busqueda, '%'))
          OR LOWER(c.apellidoPaterno) LIKE LOWER(CONCAT('%', :busqueda, '%'))
          OR LOWER(c.apellidoMaterno) LIKE LOWER(CONCAT('%', :busqueda, '%')))
    """)
    List<Ciudadano> buscarPorNombre(
            @Param("idOrg") Integer idOrganizacion,
            @Param("busqueda") String busqueda);

    List<Ciudadano> findByOrganizacionIdOrganizacionAndTelefonoPrincipal(
            Integer idOrganizacion, String telefono);

    long countByOrganizacionIdOrganizacion(Integer idOrganizacion);

    long countByOrganizacionIdOrganizacionAndActivo(
            Integer idOrganizacion, boolean activo);
}