package com.sige.promotores;

import com.sige.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promotores")
public class PromotorController {

    private final PromotorService service;

    public PromotorController(PromotorService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<ApiResponse<List<PromotorResponseDTO>>> listar(
            @RequestParam Integer idOrganizacion) {
        return ResponseEntity.ok(
                ApiResponse.ok("Promotores obtenidos", service.listar(idOrganizacion)));
    }

    @GetMapping("/inactivos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PromotorResponseDTO>>> listarInactivos(
            @RequestParam Integer idOrganizacion) {
        return ResponseEntity.ok(
                ApiResponse.ok("Promotores inactivos obtenidos", service.listarInactivos(idOrganizacion)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<ApiResponse<PromotorResponseDTO>> obtener(
            @PathVariable Integer id) {
        return ResponseEntity.ok(
                ApiResponse.ok("Promotor encontrado", service.obtenerPorId(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PromotorResponseDTO>> crear(
            @Valid @RequestBody CrearPromotorDTO dto) {
        return ResponseEntity.ok(
                ApiResponse.ok("Promotor registrado", service.crear(dto)));
    }

    @PatchMapping("/{id}/estatus")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<ApiResponse<PromotorResponseDTO>> cambiarEstatus(
            @PathVariable Integer id,
            @RequestParam Integer idEstatus) {
        return ResponseEntity.ok(
                ApiResponse.ok("Estatus actualizado",
                        service.cambiarEstatus(id, idEstatus)));
    }

    // ========== NUEVOS ENDPOINTS DELETE ==========

    /**
     * DELETE FÍSICO - Elimina permanentemente (solo ADMIN)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminarPermanente(@PathVariable Integer id) {
        service.eliminarPermanente(id);
        return ResponseEntity.ok(ApiResponse.ok("Promotor eliminado permanentemente", null));
    }

    /**
     * DELETE LÓGICO - Desactiva el promotor (solo ADMIN)
     */
    @DeleteMapping("/{id}/soft")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminarLogico(@PathVariable Integer id) {
        service.eliminarLogico(id);
        return ResponseEntity.ok(ApiResponse.ok("Promotor desactivado exitosamente", null));
    }

    /**
     * Reactivar promotor desactivado (solo ADMIN)
     */
    @PatchMapping("/{id}/reactivar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PromotorResponseDTO>> reactivar(@PathVariable Integer id) {
        PromotorResponseDTO promotor = service.reactivar(id);
        return ResponseEntity.ok(ApiResponse.ok("Promotor reactivado exitosamente", promotor));
    }
}