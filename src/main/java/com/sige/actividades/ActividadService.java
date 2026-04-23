package com.sige.actividades;

import com.sige.ciudadanos.CiudadanoRepository;
import com.sige.promotores.PromotorRepository;
import com.sige.usuarios.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActividadService {

    private final ActividadRepository actividadRepo;
    private final PromotorRepository promotorRepo;
    private final CiudadanoRepository ciudadanoRepo;
    private final UsuarioRepository usuarioRepo;

    public ActividadService(ActividadRepository actividadRepo,
            PromotorRepository promotorRepo,
            CiudadanoRepository ciudadanoRepo,
            UsuarioRepository usuarioRepo) {
        this.actividadRepo = actividadRepo;
        this.promotorRepo = promotorRepo;
        this.ciudadanoRepo = ciudadanoRepo;
        this.usuarioRepo = usuarioRepo;
    }

    public List<ActividadResponseDTO> listarPorPromotor(Integer idPromotor) {
        return actividadRepo
                .findByPromotorIdPromotor(idPromotor)
                .stream()
                .map(ActividadResponseDTO::desde)
                .toList();
    }

    public List<ActividadResponseDTO> listarPorCiudadano(Integer idCiudadano) {
        return actividadRepo
                .findByCiudadanoIdCiudadano(idCiudadano)
                .stream()
                .map(ActividadResponseDTO::desde)
                .toList();
    }

    public List<ActividadResponseDTO> listarPendientes() {
        return actividadRepo
                .findByIdResultadoActividad(1)
                .stream()
                .map(ActividadResponseDTO::desde)
                .toList();
    }

    public ActividadResponseDTO obtenerPorId(Integer id) {
        return ActividadResponseDTO.desde(buscarOFallar(id));
    }

    @Transactional
    public ActividadResponseDTO crear(CrearActividadDTO dto) {
        SeguimientoActividad a = new SeguimientoActividad();

        a.setPromotor(promotorRepo.findById(dto.idPromotor())
                .orElseThrow(() -> new RuntimeException("Promotor no encontrado")));

        if (dto.idCiudadano() != null) {
            a.setCiudadano(ciudadanoRepo.findById(dto.idCiudadano())
                    .orElseThrow(() -> new RuntimeException("Ciudadano no encontrado")));
        }

        if (dto.idRegistradoPor() != null) {
            a.setRegistradoPor(usuarioRepo.findById(dto.idRegistradoPor())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado")));
        }

        a.setIdTipoActividad(dto.idTipoActividad());
        a.setTitulo(dto.titulo());
        a.setDescripcion(dto.descripcion());
        a.setFechaProgramada(dto.fechaProgramada());
        a.setHoraProgramada(dto.horaProgramada());
        a.setIdResultadoActividad(1); // Pendiente por defecto

        return ActividadResponseDTO.desde(actividadRepo.save(a));
    }

    @Transactional
    public ActividadResponseDTO actualizarResultado(Integer id,
            ActualizarResultadoDTO dto) {
        SeguimientoActividad a = buscarOFallar(id);
        a.setIdResultadoActividad(dto.idResultadoActividad());
        a.setFechaRealizacion(dto.fechaRealizacion());
        a.setObservacionesResultado(dto.observacionesResultado());
        a.setReagendadaPara(dto.reagendadaPara());
        return ActividadResponseDTO.desde(actividadRepo.save(a));
    }

    private SeguimientoActividad buscarOFallar(Integer id) {
        return actividadRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Actividad no encontrada: " + id));
    }
}