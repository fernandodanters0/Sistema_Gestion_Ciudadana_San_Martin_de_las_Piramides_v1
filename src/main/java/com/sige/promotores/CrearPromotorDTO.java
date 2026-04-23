package com.sige.promotores;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CrearPromotorDTO(

        @NotNull(message = "La organización es obligatoria")
        Integer idOrganizacion,

        Integer idUsuario,

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El apellido paterno es obligatorio")
        String apellidoPaterno,

        String apellidoMaterno,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$",
                message = "El teléfono debe tener exactamente 10 dígitos")
        String telefono,

        @Email(message = "El correo no tiene un formato válido")
        String correoElectronico,

        @NotNull(message = "La fecha de ingreso es obligatoria")
        LocalDate fechaIngreso,

        Integer idEstatus,
        Integer cargaMaximaContactos,
        String notasInternas
) {
}