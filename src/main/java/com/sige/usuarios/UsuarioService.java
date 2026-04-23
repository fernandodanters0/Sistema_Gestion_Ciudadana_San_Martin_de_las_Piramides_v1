package com.sige.usuarios;

import com.sige.auth.SesionActivaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository     rolRepo;
    private final OrganizacionRepository orgRepo;
    private final PasswordEncoder   passwordEncoder;
    private final SesionActivaRepository sesionRepo;  // Inyectar el repositorio de sesiones

    public UsuarioService(UsuarioRepository usuarioRepo,
                          RolRepository rolRepo,
                          OrganizacionRepository orgRepo,
                          PasswordEncoder passwordEncoder,
                          SesionActivaRepository sesionRepo) {
        this.usuarioRepo     = usuarioRepo;
        this.rolRepo         = rolRepo;
        this.orgRepo         = orgRepo;
        this.passwordEncoder = passwordEncoder;
        this.sesionRepo      = sesionRepo;
    }

    public List<UsuarioResponseDTO> listar(Integer idOrganizacion) {
        return usuarioRepo
                .findByOrganizacionIdOrganizacion(idOrganizacion)
                .stream()
                .filter(Usuario::isActivo)  // Solo mostrar activos
                .map(UsuarioResponseDTO::desde)
                .toList();
    }

    public List<UsuarioResponseDTO> listarInactivos(Integer idOrganizacion) {
        return usuarioRepo
                .findByOrganizacionIdOrganizacion(idOrganizacion)
                .stream()
                .filter(u -> !u.isActivo())  // Solo inactivos
                .map(UsuarioResponseDTO::desde)
                .toList();
    }

    public UsuarioResponseDTO obtenerPorId(Integer id) {
        Usuario usuario = buscarOFallar(id);
        // Opcional: Verificar que esté activo
        if (!usuario.isActivo()) {
            throw new RuntimeException("El usuario no está activo");
        }
        return UsuarioResponseDTO.desde(usuario);
    }

    @Transactional
    public UsuarioResponseDTO crear(CrearUsuarioDTO dto) {
        if (usuarioRepo.existsByNombreUsuario(dto.nombreUsuario())) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }
        if (usuarioRepo.existsByCorreoElectronico(dto.correoElectronico())) {
            throw new RuntimeException("El correo electrónico ya está registrado");
        }

        Rol          rol = rolRepo.findById(dto.idRol())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        Organizacion org = orgRepo.findById(dto.idOrganizacion())
                .orElseThrow(() -> new RuntimeException("Organización no encontrada"));

        Usuario u = new Usuario();
        u.setNombreUsuario(dto.nombreUsuario());
        u.setCorreoElectronico(dto.correoElectronico());
        u.setContrasenaHash(passwordEncoder.encode(dto.contrasena()));
        u.setNombreCompleto(dto.nombreCompleto());
        u.setTelefono(dto.telefono());
        u.setRol(rol);
        u.setOrganizacion(org);
        u.setActivo(true);

        return UsuarioResponseDTO.desde(usuarioRepo.save(u));
    }

    @Transactional
    public UsuarioResponseDTO cambiarEstatus(Integer id, boolean activo) {
        Usuario u = buscarOFallar(id);
        u.setActivo(activo);

        // Si se está desactivando, cerrar todas sus sesiones activas
        if (!activo) {
            sesionRepo.deleteByIdUsuario(id);
        }

        return UsuarioResponseDTO.desde(usuarioRepo.save(u));
    }

    // ========== NUEVOS MÉTODOS DELETE ==========

    /**
     * DELETE FÍSICO - Elimina permanentemente el usuario de la base de datos
     * Solo debe usarse en casos excepcionales
     * Requiere rol ADMIN
     */
    @Transactional
    public void eliminarPermanente(Integer id) {
        Usuario usuario = buscarOFallar(id);

        // Prevenir eliminación del último administrador
        if (esUltimoAdministrador(usuario)) {
            throw new RuntimeException("No se puede eliminar al último administrador del sistema");
        }

        // Eliminar todas las sesiones activas del usuario
        sesionRepo.deleteByIdUsuario(id);

        // Hard delete
        usuarioRepo.delete(usuario);
    }

    /**
     * DELETE LÓGICO - Desactiva el usuario (cambia activo a false)
     * El registro permanece en la BD pero no puede iniciar sesión
     * Requiere rol ADMIN
     */
    @Transactional
    public void eliminarLogico(Integer id) {
        Usuario usuario = buscarOFallar(id);

        // Prevenir desactivación del último administrador
        if (esUltimoAdministrador(usuario)) {
            throw new RuntimeException("No se puede desactivar al último administrador del sistema");
        }

        // Verificar que no sea el usuario actualmente autenticado (opcional)
        // Esto se puede verificar en el controller con @AuthenticationPrincipal

        usuario.setActivo(false);
        usuarioRepo.save(usuario);

        // Cerrar todas sus sesiones activas
        sesionRepo.deleteByIdUsuario(id);
    }

    /**
     * Reactivar un usuario desactivado
     * Requiere rol ADMIN
     */
    @Transactional
    public UsuarioResponseDTO reactivar(Integer id) {
        Usuario usuario = buscarOFallar(id);
        if (usuario.isActivo()) {
            throw new RuntimeException("El usuario ya está activo");
        }
        usuario.setActivo(true);
        usuario.setIntentosFallidos((byte) 0);
        usuario.setBloqueadoHasta(null);
        return UsuarioResponseDTO.desde(usuarioRepo.save(usuario));
    }

    /**
     * Bloquear usuario temporalmente
     * Requiere rol ADMIN
     */
    @Transactional
    public UsuarioResponseDTO bloquear(Integer id, Integer minutos) {
        Usuario usuario = buscarOFallar(id);

        if (esUltimoAdministrador(usuario)) {
            throw new RuntimeException("No se puede bloquear al último administrador del sistema");
        }

        usuario.setActivo(false);
        usuario.setBloqueadoHasta(java.time.LocalDateTime.now().plusMinutes(minutos));
        usuarioRepo.save(usuario);

        // Cerrar todas sus sesiones activas
        sesionRepo.deleteByIdUsuario(id);

        return UsuarioResponseDTO.desde(usuario);
    }

    /**
     * Verificar si es el último administrador activo
     */
    private boolean esUltimoAdministrador(Usuario usuario) {
        // Verificar si el usuario tiene rol de ADMIN
        if (usuario.getRol() == null || !"ADMIN".equals(usuario.getRol().getNombreRol())) {
            return false;
        }

        // Contar cuántos administradores activos hay
        long adminsActivos = usuarioRepo.findAll().stream()
                .filter(u -> u.isActivo())
                .filter(u -> u.getRol() != null && "ADMIN".equals(u.getRol().getNombreRol()))
                .count();

        return adminsActivos <= 1;
    }

    private Usuario buscarOFallar(Integer id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + id));
    }
}