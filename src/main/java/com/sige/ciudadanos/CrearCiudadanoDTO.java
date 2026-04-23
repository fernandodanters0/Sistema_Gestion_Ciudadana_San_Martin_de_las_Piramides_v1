package com.sige.ciudadanos;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CrearCiudadanoDTO(

        @NotNull(message = "La organización es obligatoria")
        Integer idOrganizacion,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido paterno es obligatorio")
        @Size(max = 50, message = "El apellido paterno no puede superar 50 caracteres")
        String apellidoPaterno,

        String apellidoMaterno,

        LocalDate fechaNacimiento,

        @Pattern(regexp = "^[A-Z]{4}[0-9]{6}[A-Z0-9]{8}$",
                message = "El CURP no tiene el formato correcto")
        String curp,

        @NotBlank(message = "El teléfono principal es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$",
                message = "El teléfono debe tener exactamente 10 dígitos")
        String telefonoPrincipal,

        @Pattern(regexp = "^[0-9]{10}$",
                message = "El teléfono secundario debe tener exactamente 10 dígitos")
        String telefonoSecundario,

        @Email(message = "El correo no tiene un formato válido")
        String correoElectronico,

        Integer idSeccion,
        boolean consentimiento,
        Integer idMedioContacto,
        String horarioContacto,
        Integer nivelPrivacidadDatos
) {
}