package com.sige.promotores;

import com.sige.usuarios.OrganizacionRepository;
import com.sige.usuarios.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PromotorService {

    private final PromotorRepository     promotorRepo;
    private final OrganizacionRepository orgRepo;
    private final UsuarioRepository      usuarioRepo;

    public PromotorService(PromotorRepository promotorRepo,
                           OrganizacionRepository orgRepo,
                           UsuarioRepository usuarioRepo) {
        this.promotorRepo = promotorRepo;
        this.orgRepo      = orgRepo;
        this.usuarioRepo  = usuarioRepo;
    }

    public List<PromotorResponseDTO> listar(Integer idOrganizacion) {
        return promotorRepo
                .findByOrganizacionIdOrganizacion(idOrganizacion)
                .stream()
                .filter(p -> p.isActivo())  // Solo activos
                .map(PromotorResponseDTO::desde)
                .toList();
    }

    public List<PromotorResponseDTO> listarInactivos(Integer idOrganizacion) {
        return promotorRepo
                .findByOrganizacionIdOrganizacion(idOrganizacion)
                .stream()
                .filter(p -> !p.isActivo())  // Solo inactivos (activo = false)
                .map(PromotorResponseDTO::desde)
                .toList();
    }

    public PromotorResponseDTO obtenerPorId(Integer id) {
        Promotor promotor = buscarOFallar(id);
        // Opcional: lanzar error si está inactivo
        // if (!promotor.isActivo()) {
        //     throw new RuntimeException("El promotor no está activo");
        // }
        return PromotorResponseDTO.desde(promotor);
    }

    @Transactional
    public PromotorResponseDTO crear(CrearPromotorDTO dto) {
        Promotor p = new Promotor();
        p.setOrganizacion(orgRepo.findById(dto.idOrganizacion())
                .orElseThrow(() -> new RuntimeException("Organización no encontrada")));
        p.setNombre(dto.nombre());
        p.setApellidoPaterno(dto.apellidoPaterno());
        p.setApellidoMaterno(dto.apellidoMaterno());
        p.setTelefono(dto.telefono());
        p.setCorreoElectronico(dto.correoElectronico());
        p.setFechaIngreso(dto.fechaIngreso());
        p.setIdEstatus(dto.idEstatus() != null ? dto.idEstatus() : 1);
        p.setCargaMaximaContactos(
                dto.cargaMaximaContactos() != null ? dto.cargaMaximaContactos() : 100);
        p.setNotasInternas(dto.notasInternas());
        p.setActivo(true);  // Nuevo promotor activo por defecto

        if (dto.idUsuario() != null) {
            p.setUsuario(usuarioRepo.findById(dto.idUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado")));
        }

        return PromotorResponseDTO.desde(promotorRepo.save(p));
    }

    @Transactional
    public PromotorResponseDTO cambiarEstatus(Integer id, Integer idEstatus) {
        Promotor p = buscarOFallar(id);
        p.setIdEstatus(idEstatus);
        return PromotorResponseDTO.desde(promotorRepo.save(p));
    }

    // ========== NUEVOS MÉTODOS DELETE ==========

    /**
     * DELETE FÍSICO - Elimina permanentemente (solo ADMIN)
     */
    @Transactional
    public void eliminarPermanente(Integer id) {
        Promotor promotor = buscarOFallar(id);
        promotorRepo.delete(promotor);
    }

    /**
     * DELETE LÓGICO - Desactiva el promotor (cambia activo a false)
     */
    @Transactional
    public void eliminarLogico(Integer id) {
        Promotor promotor = buscarOFallar(id);
        promotor.setActivo(false);
        promotorRepo.save(promotor);
    }

    /**
     * Reactivar promotor desactivado
     */
    @Transactional
    public PromotorResponseDTO reactivar(Integer id) {
        Promotor promotor = buscarOFallar(id);
        if (promotor.isActivo()) {
            throw new RuntimeException("El promotor ya está activo");
        }
        promotor.setActivo(true);
        return PromotorResponseDTO.desde(promotorRepo.save(promotor));
    }

    private Promotor buscarOFallar(Integer id) {
        return promotorRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Promotor no encontrado: " + id));
    }
}