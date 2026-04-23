package com.sige.usuarios;

import jakarta.validation.constraints.*;

public record CrearUsuarioDTO(

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 3, max = 30, message = "El nombre de usuario debe tener entre 3 y 30 caracteres")
        String nombreUsuario,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String correoElectronico,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String contrasena,

        @NotBlank(message = "El nombre completo es obligatorio")
        String nombreCompleto,

        String telefono,

        @NotNull(message = "El rol es obligatorio")
        Integer idRol,

        @NotNull(message = "La organización es obligatoria")
        Integer idOrganizacion
) {
}