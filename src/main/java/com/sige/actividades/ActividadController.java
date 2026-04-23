package com.sige.actividades;

import com.sige.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actividades")
public class ActividadController {

    private final ActividadService service;

    public ActividadController(ActividadService service) {
        this.service = service;
    }

    @GetMapping("/promotor/{idPromotor}")
    public ResponseEntity<ApiResponse<List<ActividadResponseDTO>>> porPromotor(
            @PathVariable Integer idPromotor) {
        return ResponseEntity.ok(
                ApiResponse.ok("Actividades del promotor",
                        service.listarPorPromotor(idPromotor)));
    }

    @GetMapping("/ciudadano/{idCiudadano}")
    public ResponseEntity<ApiResponse<List<ActividadResponseDTO>>> porCiudadano(
            @PathVariable Integer idCiudadano) {
        return ResponseEntity.ok(
                ApiResponse.ok("Actividades del ciudadano",
                        service.listarPorCiudadano(idCiudadano)));
    }

    @GetMapping("/pendientes")
    public ResponseEntity<ApiResponse<List<ActividadResponseDTO>>> pendientes() {
        return ResponseEntity.ok(
                ApiResponse.ok("Actividades pendientes",
                        service.listarPendientes()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ActividadResponseDTO>> obtener(
            @PathVariable Integer id) {
        return ResponseEntity.ok(
                ApiResponse.ok("Actividad encontrada",
                        service.obtenerPorId(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ActividadResponseDTO>> crear(
            @Valid @RequestBody CrearActividadDTO dto) {
        return ResponseEntity.ok(
                ApiResponse.ok("Actividad registrada", service.crear(dto)));
    }

    @PatchMapping("/{id}/resultado")
    public ResponseEntity<ApiResponse<ActividadResponseDTO>> actualizarResultado(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarResultadoDTO dto) {
        return ResponseEntity.ok(
                ApiResponse.ok("Resultado actualizado",
                        service.actualizarResultado(id, dto)));
    }
}