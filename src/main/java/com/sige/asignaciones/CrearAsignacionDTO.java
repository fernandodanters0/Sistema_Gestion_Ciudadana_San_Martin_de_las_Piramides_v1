package com.sige.asignaciones;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CrearAsignacionDTO(

        @NotNull(message = "El promotor es obligatorio")
        Integer idPromotor,

        @NotNull(message = "La sección es obligatoria")
        Integer idSeccion,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio,

        LocalDate fechaFin,
        String    motivo,

        @NotNull(message = "El usuario que asigna es obligatorio")
        Integer idAsignadoPor
) {}