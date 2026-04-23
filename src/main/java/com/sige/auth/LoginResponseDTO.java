package com.sige.auth;

public record LoginResponseDTO(
        String token,
        long   expiracion,   // timestamp Unix en milisegundos
        UsuarioInfoDTO usuario
) {
    public record UsuarioInfoDTO(
            Integer idUsuario,
            String  nombreCompleto,
            String  nombreRol,
            Byte nivelAcceso
    ) {}
}