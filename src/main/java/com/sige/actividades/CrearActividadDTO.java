package com.sige.actividades;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CrearActividadDTO(

        Integer idCiudadano,      // opcional — puede ser actividad sin ciudadano

        @NotNull(message = "El promotor es obligatorio")
        Integer idPromotor,

        @NotNull(message = "El tipo de actividad es obligatorio")
        Integer idTipoActividad,

        @NotBlank(message = "El título es obligatorio")
        String titulo,

        String descripcion,

        @NotNull(message = "La fecha programada es obligatoria")
        LocalDate fechaProgramada,

        LocalTime horaProgramada,
        Integer idRegistradoPor
) {
}