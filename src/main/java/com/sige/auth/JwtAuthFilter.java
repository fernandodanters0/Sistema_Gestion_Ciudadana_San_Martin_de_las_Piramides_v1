package com.sige.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final SesionActivaRepository sesionRepo;

    public JwtAuthFilter(JwtUtil jwtUtil,
                         @Lazy UserDetailsService userDetailsService,
                         SesionActivaRepository sesionRepo) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.sesionRepo = sesionRepo;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath();
        log.debug("Procesando petición: {} {}", request.getMethod(), path);

        // Excluir SOLO rutas verdaderamente públicas
        // IMPORTANTE: NO excluir /api/auth/logout porque requiere autenticación
        if (isPublicPath(path)) {
            log.debug("Ruta pública, omitiendo filtro JWT");
            chain.doFilter(request, response);
            return;
        }

        // Para todas las demás rutas (incluyendo /api/auth/logout), procesar el token
        final String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            log.warn("No se encontró token Bearer en la petición: {}", path);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token no proporcionado");
            return;
        }

        String token = header.substring(7);
        log.debug("Token recibido: {}...", token.substring(0, Math.min(20, token.length())));

        try {
            // Validar estructura y firma del token
            if (!jwtUtil.esValido(token)) {
                log.warn("Token inválido o expirado");
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o expirado");
                return;
            }

            // Extraer username del token
            String username = jwtUtil.extraerUsuario(token);
            if (username == null) {
                log.warn("No se pudo extraer username del token");
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token mal formado");
                return;
            }

            log.debug("Username extraído del token: {}", username);

            // Verificar que no haya autenticación previa
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // Validar sesión en base de datos
                String tokenHash = hashToken(token);
                boolean sesionActiva = sesionRepo.existsByTokenHash(tokenHash);

                if (!sesionActiva) {
                    log.warn("Sesión no encontrada o inactiva para usuario: {}", username);
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Sesión inválida o cerrada");
                    return;
                }

                log.debug("Sesión válida encontrada para usuario: {}", username);

                // Cargar detalles del usuario
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Crear autenticación
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());

                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);

                log.debug("Usuario autenticado exitosamente: {}", username);
            }

        } catch (UsernameNotFoundException e) {
            log.error("Usuario no encontrado: {}", e.getMessage());
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Usuario no encontrado");
            return;
        } catch (Exception e) {
            log.error("Error en autenticación JWT: ", e);
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Error de autenticación");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        // SOLO el login es público (NO toda /api/auth/)
        return path.equals("/api/auth/login") ||      // Solo login es público
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-resources") ||
                path.startsWith("/webjars") ||
                path.equals("/actuator/health");
        // NOTA: /api/auth/logout NO está aquí - requiere autenticación
        // NOTA: /api/auth/cambiar-contrasena NO está aquí - requiere autenticación
        // NOTA: /api/auth/me NO está aquí - requiere autenticación
    }

    private String hashToken(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error al hashear token", e);
        }
    }
}