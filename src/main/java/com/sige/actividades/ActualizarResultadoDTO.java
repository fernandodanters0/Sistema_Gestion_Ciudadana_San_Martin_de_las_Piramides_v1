package com.sige.actividades;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ActualizarResultadoDTO(

        @NotNull(message = "El resultado es obligatorio")
        Integer idResultadoActividad,

        LocalDate fechaRealizacion,
        String    observacionesResultado,
        LocalDate reagendadaPara
) {}