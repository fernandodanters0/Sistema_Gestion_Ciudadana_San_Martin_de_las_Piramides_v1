package com.sige.asignaciones;

import com.sige.promotores.PromotorRepository;
import com.sige.secciones.SeccionRepository;
import com.sige.usuarios.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AsignacionService {

    private final AsignacionRepository asignacionRepo;
    private final PromotorRepository   promotorRepo;
    private final SeccionRepository    seccionRepo;
    private final UsuarioRepository    usuarioRepo;

    public AsignacionService(AsignacionRepository asignacionRepo,
                             PromotorRepository promotorRepo,
                             SeccionRepository seccionRepo,
                             UsuarioRepository usuarioRepo) {
        this.asignacionRepo = asignacionRepo;
        this.promotorRepo   = promotorRepo;
        this.seccionRepo    = seccionRepo;
        this.usuarioRepo    = usuarioRepo;
    }

    public List<AsignacionResponseDTO> listarPorPromotor(Integer idPromotor) {
        return asignacionRepo
                .findByPromotorIdPromotor(idPromotor)
                .stream()
                .map(AsignacionResponseDTO::desde)
                .toList();
    }

    public List<AsignacionResponseDTO> listarPorSeccion(Integer idSeccion) {
        return asignacionRepo
                .findBySeccionIdSeccion(idSeccion)
                .stream()
                .map(AsignacionResponseDTO::desde)
                .toList();
    }

    @Transactional
    public AsignacionResponseDTO crear(CrearAsignacionDTO dto) {

        // Verificar que no exista ya una asignación activa
        // para el mismo promotor y sección
        if (asignacionRepo.existsByPromotorIdPromotorAndSeccionIdSeccionAndActivo(
                dto.idPromotor(), dto.idSeccion(), true)) {
            throw new RuntimeException(
                    "El promotor ya tiene una asignación activa en esa sección");
        }

        AsignacionSeccionPromotor a = new AsignacionSeccionPromotor();
        a.setPromotor(promotorRepo.findById(dto.idPromotor())
                .orElseThrow(() -> new RuntimeException("Promotor no encontrado")));
        a.setSeccion(seccionRepo.findById(dto.idSeccion())
                .orElseThrow(() -> new RuntimeException("Sección no encontrada")));
        a.setFechaInicio(dto.fechaInicio());
        a.setFechaFin(dto.fechaFin());
        a.setMotivo(dto.motivo());
        a.setActivo(true);
        a.setAsignadoPor(usuarioRepo.findById(dto.idAsignadoPor())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado")));

        return AsignacionResponseDTO.desde(asignacionRepo.save(a));
    }

    @Transactional
    public AsignacionResponseDTO desactivar(Integer id) {
        AsignacionSeccionPromotor a = asignacionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));
        a.setActivo(false);
        return AsignacionResponseDTO.desde(asignacionRepo.save(a));
    }
}