package com.sige.usuarios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Busca por nombre de usuario — usado por Spring Security y AuthService
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    // Verifica duplicados al crear un usuario nuevo
    boolean existsByNombreUsuario(String nombreUsuario);
    boolean existsByCorreoElectronico(String correoElectronico);

    // Lista usuarios de una organización
    List<Usuario> findByOrganizacionIdOrganizacion(Integer idOrganizacion);
}