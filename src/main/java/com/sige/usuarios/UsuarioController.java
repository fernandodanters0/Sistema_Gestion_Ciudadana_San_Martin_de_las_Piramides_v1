package com.sige.usuarios;

import com.sige.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UsuarioResponseDTO>>> listar(@RequestParam Integer idOrganizacion) {
        return ResponseEntity.ok(ApiResponse.ok("Usuarios obtenidos", service.listar(idOrganizacion)));
    }

    @GetMapping("/inactivos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UsuarioResponseDTO>>> listarInactivos(@RequestParam Integer idOrganizacion) {
        return ResponseEntity.ok(ApiResponse.ok("Usuarios inactivos obtenidos", service.listarInactivos(idOrganizacion)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.ok("Usuario encontrado", service.obtenerPorId(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> crear(@Valid @RequestBody CrearUsuarioDTO dto) {
        return ResponseEntity.ok(ApiResponse.ok("Usuario creado", service.crear(dto)));
    }

    @PatchMapping("/{id}/activo")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> cambiarEstatus(
            @PathVariable Integer id,
            @RequestParam boolean activo) {
        return ResponseEntity.ok(ApiResponse.ok("Estatus actualizado", service.cambiarEstatus(id, activo)));
    }

    // ========== NUEVOS ENDPOINTS DELETE ==========

    /**
     * DELETE FÍSICO - Elimina permanentemente (solo ADMIN)
     * ¡CUIDADO! Esta acción no se puede deshacer
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminarPermanente(@PathVariable Integer id) {
        service.eliminarPermanente(id);
        return ResponseEntity.ok(ApiResponse.ok("Usuario eliminado permanentemente", null));
    }

    /**
     * DELETE LÓGICO - Desactiva el usuario (solo ADMIN)
     * El usuario no podrá iniciar sesión pero sus datos se conservan
     */
    @DeleteMapping("/{id}/soft")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminarLogico(@PathVariable Integer id) {
        service.eliminarLogico(id);
        return ResponseEntity.ok(ApiResponse.ok("Usuario desactivado exitosamente", null));
    }

    /**
     * Reactivar usuario desactivado (solo ADMIN)
     */
    @PatchMapping("/{id}/reactivar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> reactivar(@PathVariable Integer id) {
        UsuarioResponseDTO usuario = service.reactivar(id);
        return ResponseEntity.ok(ApiResponse.ok("Usuario reactivado exitosamente", usuario));
    }

    /**
     * Bloquear usuario temporalmente (solo ADMIN)
     */
    @PatchMapping("/{id}/bloquear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> bloquear(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "30") Integer minutos) {
        UsuarioResponseDTO usuario = service.bloquear(id, minutos);
        return ResponseEntity.ok(ApiResponse.ok("Usuario bloqueado por " + minutos + " minutos", usuario));
    }
}