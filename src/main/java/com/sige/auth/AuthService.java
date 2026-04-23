package com.sige.auth;

import com.sige.usuarios.Usuario;
import com.sige.usuarios.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final int MAX_INTENTOS      = 5;
    private static final int MINUTOS_BLOQUEO   = 30;

    private final UsuarioRepository      usuarioRepo;
    private final SesionActivaRepository sesionRepo;
    private final JwtUtil                jwtUtil;
    private final PasswordEncoder        passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepo,
                       SesionActivaRepository sesionRepo,
                       JwtUtil jwtUtil,
                       PasswordEncoder passwordEncoder) {
        this.usuarioRepo     = usuarioRepo;
        this.sesionRepo      = sesionRepo;
        this.jwtUtil         = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LoginResponseDTO login(LoginRequestDTO dto, String dispositivo) {

        // 1. Buscar el usuario
        Usuario usuario = usuarioRepo.findByNombreUsuario(dto.nombreUsuario())
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas"));

        // 2. Verificar que esté activo
        if (!usuario.isActivo()) {
            throw new RuntimeException("La cuenta está inactiva. Contacta al administrador.");
        }

        // 3. Verificar bloqueo temporal
        if (usuario.getBloqueadoHasta() != null
                && usuario.getBloqueadoHasta().isAfter(LocalDateTime.now())) {
            throw new RuntimeException(
                    "Cuenta bloqueada temporalmente por múltiples intentos fallidos. " +
                            "Intenta de nuevo en " + MINUTOS_BLOQUEO + " minutos.");
        }

        // 4. Verificar contraseña
        if (!passwordEncoder.matches(dto.contrasena(), usuario.getContrasenaHash())) {
            registrarIntentoFallido(usuario);
            throw new RuntimeException("Credenciales incorrectas");
        }

        // 5. Resetear intentos fallidos al hacer login exitoso
        usuario.setIntentosFallidos((byte) 0);
        usuario.setBloqueadoHasta(null);
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepo.save(usuario);

        // 6. Sesión única: eliminar sesión anterior si existe
        sesionRepo.deleteByIdUsuario(usuario.getIdUsuario());

        // 7. Generar token JWT
        String token = jwtUtil.generarToken(usuario.getNombreUsuario());

        // 8. Guardar sesión activa en BD
        SesionActiva sesion = new SesionActiva();
        sesion.setIdUsuario(usuario.getIdUsuario());
        sesion.setTokenHash(hashToken(token));
        sesion.setFechaExpiracion(
                LocalDateTime.now().plusSeconds(jwtUtil.getExpiration() / 1000));
        sesion.setDispositivo(dispositivo);
        sesionRepo.save(sesion);

        // 9. Construir y devolver respuesta
        LoginResponseDTO.UsuarioInfoDTO info = new LoginResponseDTO.UsuarioInfoDTO(
                usuario.getIdUsuario(),
                usuario.getNombreCompleto(),
                usuario.getRol().getNombreRol(),
                usuario.getRol().getNivelAcceso()
        );

        return new LoginResponseDTO(token, jwtUtil.getExpiration(), info);
    }

    @Transactional
    public void logout(String token) {
        String hash = hashToken(token);
        sesionRepo.findByTokenHash(hash).ifPresent(sesionRepo::delete);
    }

    private void registrarIntentoFallido(Usuario usuario) {
        int intentos = usuario.getIntentosFallidos() + 1;
        usuario.setIntentosFallidos((byte) intentos);

        if (intentos >= MAX_INTENTOS) {
            usuario.setBloqueadoHasta(
                    LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEO));
        }
        usuarioRepo.save(usuario);
    }

    private String hashToken(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error al procesar el token");
        }
    }

    @Transactional
    public void cambiarContrasena(String token, CambiarContrasenaDTO dto) {

        // Obtener usuario desde el token
        String  nombreUsuario = jwtUtil.extraerUsuario(token);
        Usuario usuario = usuarioRepo.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar que la contraseña actual es correcta
        if (!passwordEncoder.matches(dto.contrasenaActual(), usuario.getContrasenaHash())) {
            throw new RuntimeException("La contraseña actual es incorrecta");
        }

        // Actualizar contraseña
        usuario.setContrasenaHash(passwordEncoder.encode(dto.contrasenaNueva()));
        usuario.setRequiereCambioContrasena(false);
        usuario.setFechaCambioContrasena(LocalDateTime.now());
        usuarioRepo.save(usuario);
    }
}