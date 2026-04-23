package com.sige.ciudadanos;

import com.sige.secciones.SeccionRepository;
import com.sige.usuarios.OrganizacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CiudadanoService {

    private final CiudadanoRepository    ciudadanoRepo;
    private final OrganizacionRepository orgRepo;
    private final SeccionRepository      seccionRepo;

    public CiudadanoService(CiudadanoRepository ciudadanoRepo,
                            OrganizacionRepository orgRepo,
                            SeccionRepository seccionRepo) {
        this.ciudadanoRepo = ciudadanoRepo;
        this.orgRepo       = orgRepo;
        this.seccionRepo   = seccionRepo;
    }

    public List<CiudadanoResponseDTO> listar(Integer idOrganizacion) {
        return ciudadanoRepo
                .findByOrganizacionIdOrganizacion(idOrganizacion)
                .stream()
                .filter(Ciudadano::isActivo)  // Solo mostrar activos
                .map(CiudadanoResponseDTO::desde)
                .toList();
    }

    public List<CiudadanoResponseDTO> buscar(Integer idOrganizacion,
                                             String busqueda) {
        return ciudadanoRepo
                .buscarPorNombre(idOrganizacion, busqueda)
                .stream()
                .filter(Ciudadano::isActivo)  // Solo mostrar activos
                .map(CiudadanoResponseDTO::desde)
                .toList();
    }

    public CiudadanoResponseDTO obtenerPorId(Integer id) {
        Ciudadano ciudadano = buscarOFallar(id);
        // Verificar que esté activo (opcional)
        if (!ciudadano.isActivo()) {
            throw new RuntimeException("Ciudadano no está activo");
        }
        return CiudadanoResponseDTO.desde(ciudadano);
    }

    @Transactional
    public CiudadanoResponseDTO crear(CrearCiudadanoDTO dto) {
        Ciudadano c = new Ciudadano();
        c.setOrganizacion(orgRepo.findById(dto.idOrganizacion())
                .orElseThrow(() -> new RuntimeException("Organización no encontrada")));
        c.setNombre(dto.nombre());
        c.setApellidoPaterno(dto.apellidoPaterno());
        c.setApellidoMaterno(dto.apellidoMaterno());
        c.setFechaNacimiento(dto.fechaNacimiento());
        c.setCurp(dto.curp() != null
                ? dto.curp().toUpperCase() : null);
        c.setTelefonoPrincipal(dto.telefonoPrincipal());
        c.setTelefonoSecundario(dto.telefonoSecundario());
        c.setCorreoElectronico(dto.correoElectronico());
        c.setConsentimiento(dto.consentimiento());
        if (dto.consentimiento()) {
            c.setFechaConsentimiento(LocalDateTime.now());
        }
        c.setIdMedioContacto(
                dto.idMedioContacto() != null ? dto.idMedioContacto() : 5);
        c.setHorarioContacto(dto.horarioContacto());
        c.setNivelPrivacidadDatos(
                dto.nivelPrivacidadDatos() != null ? dto.nivelPrivacidadDatos() : 3);
        c.setActivo(true); // Nuevo ciudadano activo por defecto

        if (dto.idSeccion() != null) {
            c.setSeccion(seccionRepo.findById(dto.idSeccion())
                    .orElseThrow(() -> new RuntimeException("Sección no encontrada")));
        }

        return CiudadanoResponseDTO.desde(ciudadanoRepo.save(c));
    }

    @Transactional
    public CiudadanoResponseDTO actualizar(Integer id, CrearCiudadanoDTO dto) {
        Ciudadano c = buscarOFallar(id);
        c.setNombre(dto.nombre());
        c.setApellidoPaterno(dto.apellidoPaterno());
        c.setApellidoMaterno(dto.apellidoMaterno());
        c.setFechaNacimiento(dto.fechaNacimiento());
        c.setCurp(dto.curp() != null ? dto.curp().toUpperCase() : null);
        c.setTelefonoPrincipal(dto.telefonoPrincipal());
        c.setTelefonoSecundario(dto.telefonoSecundario());
        c.setCorreoElectronico(dto.correoElectronico());
        c.setIdMedioContacto(dto.idMedioContacto());
        c.setHorarioContacto(dto.horarioContacto());
        c.setNivelPrivacidadDatos(dto.nivelPrivacidadDatos());

        if (dto.idSeccion() != null) {
            c.setSeccion(seccionRepo.findById(dto.idSeccion())
                    .orElseThrow(() -> new RuntimeException("Sección no encontrada")));
        }
        return CiudadanoResponseDTO.desde(ciudadanoRepo.save(c));
    }

    @Transactional
    public CiudadanoResponseDTO cambiarEstatus(Integer id, boolean activo) {
        Ciudadano c = buscarOFallar(id);
        c.setActivo(activo);
        return CiudadanoResponseDTO.desde(ciudadanoRepo.save(c));
    }

    // ========== NUEVOS MÉTODOS DELETE ==========

    /**
     * DELETE FÍSICO - Elimina permanentemente el ciudadano de la base de datos
     * Solo debe usarse en casos excepcionales (ej: datos duplicados, pruebas)
     * Requiere rol ADMIN
     */
    @Transactional
    public void eliminarPermanente(Integer id) {
        Ciudadano ciudadano = buscarOFallar(id);

        // Verificar si tiene dependencias (solicitudes, trámites, etc.)
        // Si tu sistema tiene tablas relacionadas, verifica aquí
        // Ejemplo: long tramitesCount = tramiteRepository.countByCiudadanoId(id);
        // if (tramitesCount > 0) {
        //     throw new RuntimeException("No se puede eliminar el ciudadano porque tiene " +
        //                               tramitesCount + " trámites asociados");
        // }

        ciudadanoRepo.delete(ciudadano);
    }

    /**
     * DELETE LÓGICO - Desactiva el ciudadano (cambia activo a false)
     * El registro permanece en la BD pero no aparece en listados
     * Requiere rol ADMIN o PROMOTOR
     */
    @Transactional
    public void eliminarLogico(Integer id) {
        Ciudadano ciudadano = buscarOFallar(id);

        // Verificar si tiene trámites en progreso (opcional)
        // if (tieneTramitesEnProgreso(id)) {
        //     throw new RuntimeException("No se puede desactivar el ciudadano porque tiene trámites en progreso");
        // }

        ciudadano.setActivo(false);
        ciudadanoRepo.save(ciudadano);
    }

    /**
     * Obtener ciudadanos inactivos (eliminados lógicamente)
     * Útil para administradores que quieran reactivar
     */
    public List<CiudadanoResponseDTO> listarInactivos(Integer idOrganizacion) {
        return ciudadanoRepo
                .findByOrganizacionIdOrganizacion(idOrganizacion)
                .stream()
                .filter(c -> !c.isActivo())  // Solo inactivos
                .map(CiudadanoResponseDTO::desde)
                .toList();
    }

    /**
     * Reactivar un ciudadano desactivado
     */
    @Transactional
    public CiudadanoResponseDTO reactivar(Integer id) {
        Ciudadano ciudadano = buscarOFallar(id);
        if (ciudadano.isActivo()) {
            throw new RuntimeException("El ciudadano ya está activo");
        }
        ciudadano.setActivo(true);
        return CiudadanoResponseDTO.desde(ciudadanoRepo.save(ciudadano));
    }

    private Ciudadano buscarOFallar(Integer id) {
        return ciudadanoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Ciudadano no encontrado: " + id));
    }
}