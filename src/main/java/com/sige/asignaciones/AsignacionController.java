package com.sige.asignaciones;

import com.sige.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asignaciones")
public class AsignacionController {

    private final AsignacionService service;

    public AsignacionController(AsignacionService service) {
        this.service = service;
    }

    @GetMapping("/promotor/{idPromotor}")
    public ResponseEntity<ApiResponse<List<AsignacionResponseDTO>>> porPromotor(
            @PathVariable Integer idPromotor) {
        return ResponseEntity.ok(
                ApiResponse.ok("Asignaciones del promotor",
                        service.listarPorPromotor(idPromotor)));
    }

    @GetMapping("/seccion/{idSeccion}")
    public ResponseEntity<ApiResponse<List<AsignacionResponseDTO>>> porSeccion(
            @PathVariable Integer idSeccion) {
        return ResponseEntity.ok(
                ApiResponse.ok("Asignaciones de la sección",
                        service.listarPorSeccion(idSeccion)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AsignacionResponseDTO>> crear(
            @Valid @RequestBody CrearAsignacionDTO dto) {
        return ResponseEntity.ok(
                ApiResponse.ok("Asignación registrada", service.crear(dto)));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ApiResponse<AsignacionResponseDTO>> desactivar(
            @PathVariable Integer id) {
        return ResponseEntity.ok(
                ApiResponse.ok("Asignación desactivada", service.desactivar(id)));
    }
}