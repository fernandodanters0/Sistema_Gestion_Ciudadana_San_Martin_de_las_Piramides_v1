package com.sige.ciudadanos;

import com.sige.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ciudadanos")
public class CiudadanoController {

    private final CiudadanoService service;

    public CiudadanoController(CiudadanoService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROMOTOR', 'OPERADOR')")
    public ResponseEntity<ApiResponse<List<CiudadanoResponseDTO>>> listar(
            @RequestParam Integer idOrganizacion,
            @RequestParam(required = false) String busqueda) {

        List<CiudadanoResponseDTO> resultado = (busqueda != null && !busqueda.isBlank())
                ? service.buscar(idOrganizacion, busqueda)
                : service.listar(idOrganizacion);

        return ResponseEntity.ok(
                ApiResponse.ok("Ciudadanos obtenidos", resultado));
    }

    @GetMapping("/inactivos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CiudadanoResponseDTO>>> listarInactivos(
            @RequestParam Integer idOrganizacion) {
        List<CiudadanoResponseDTO> resultado = service.listarInactivos(idOrganizacion);
        return ResponseEntity.ok(
                ApiResponse.ok("Ciudadanos inactivos obtenidos", resultado));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROMOTOR', 'OPERADOR')")
    public ResponseEntity<ApiResponse<CiudadanoResponseDTO>> obtener(
            @PathVariable Integer id) {
        return ResponseEntity.ok(
                ApiResponse.ok("Ciudadano encontrado", service.obtenerPorId(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROMOTOR')")
    public ResponseEntity<ApiResponse<CiudadanoResponseDTO>> crear(
            @Valid @RequestBody CrearCiudadanoDTO dto) {
        return ResponseEntity.ok(
                ApiResponse.ok("Ciudadano registrado", service.crear(dto)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROMOTOR')")
    public ResponseEntity<ApiResponse<CiudadanoResponseDTO>> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody CrearCiudadanoDTO dto) {
        return ResponseEntity.ok(
                ApiResponse.ok("Ciudadano actualizado", service.actualizar(id, dto)));
    }

    @PatchMapping("/{id}/activo")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROMOTOR')")
    public ResponseEntity<ApiResponse<CiudadanoResponseDTO>> cambiarEstatus(
            @PathVariable Integer id,
            @RequestParam boolean activo) {
        return ResponseEntity.ok(
                ApiResponse.ok("Estatus actualizado", service.cambiarEstatus(id, activo)));
    }

    // ========== ENDPOINTS DELETE ==========

    /**
     * DELETE FÍSICO - Elimina permanentemente (solo ADMIN)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminarPermanente(@PathVariable Integer id) {
        service.eliminarPermanente(id);
        return ResponseEntity.ok(ApiResponse.ok("Ciudadano eliminado permanentemente", null));
    }

    /**
     * DELETE LÓGICO - Desactiva el ciudadano (ADMIN o PROMOTOR)
     */
    @DeleteMapping("/{id}/soft")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROMOTOR')")
    public ResponseEntity<ApiResponse<Void>> eliminarLogico(@PathVariable Integer id) {
        service.eliminarLogico(id);
        return ResponseEntity.ok(ApiResponse.ok("Ciudadano desactivado exitosamente", null));
    }

    /**
     * Reactivar ciudadano desactivado (solo ADMIN)
     */
    @PatchMapping("/{id}/reactivar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CiudadanoResponseDTO>> reactivar(@PathVariable Integer id) {
        CiudadanoResponseDTO ciudadano = service.reactivar(id);
        return ResponseEntity.ok(ApiResponse.ok("Ciudadano reactivado exitosamente", ciudadano));
    }
}