package com.sige.usuarios;

// Lo que se devuelve al frontend — sin contrasenaHash nunca
public record UsuarioResponseDTO(
        Integer idUsuario,
        String  nombreUsuario,
        String  correoElectronico,
        String  nombreCompleto,
        String  telefono,
        String  nombreRol,
        Byte nivelAcceso,
        boolean activo,
        boolean requiereCambioContrasena
) {
    // Constructor estático para convertir desde entidad
    public static UsuarioResponseDTO desde(Usuario u) {
        return new UsuarioResponseDTO(
                u.getIdUsuario(),
                u.getNombreUsuario(),
                u.getCorreoElectronico(),
                u.getNombreCompleto(),
                u.getTelefono(),
                u.getRol().getNombreRol(),
                u.getRol().getNivelAcceso(),
                u.isActivo(),
                u.isRequiereCambioContrasena()
        );
    }
}