package com.sige.auth;

import com.sige.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Ruta pública — no requiere token
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO dto,
            HttpServletRequest request) {

        String dispositivo = request.getHeader("User-Agent");
        LoginResponseDTO response = authService.login(dto, dispositivo);
        return ResponseEntity.ok(ApiResponse.ok("Login exitoso", response));
    }

    // Requiere token válido en el header Authorization
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            authService.logout(header.substring(7));
        }
        return ResponseEntity.ok(ApiResponse.ok("Sesión cerrada", null));
    }

    // Devuelve los datos del usuario autenticado actualmente
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDetails>> me(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok("Usuario autenticado", userDetails));
    }

    // Cambiar contraseña — obligatorio si requiere_cambio_contrasena = true
    @PatchMapping("/cambiar-contrasena")
    protected ResponseEntity<ApiResponse<Void>> cambiarContrasena(
            @Valid @RequestBody CambiarContrasenaDTO dto,
            HttpServletRequest request) {

        String header = request.getHeader("Authorization");
        String token  = header.substring(7);
        authService.cambiarContrasena(token, dto);
        return ResponseEntity.ok(ApiResponse.ok("Contraseña actualizada correctamente", null));
    }
}