package com.sige.actividades;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ActividadResponseDTO(
        Integer      idActividad,
        Integer      idCiudadano,
        String       nombreCiudadano,
        Integer      idPromotor,
        String       nombrePromotor,
        Integer      idTipoActividad,
        String       tipoActividadNombre,
        String       titulo,
        String       descripcion,
        LocalDate    fechaProgramada,
        LocalTime    horaProgramada,
        LocalDate    fechaRealizacion,
        Integer      idResultadoActividad,
        String       resultadoNombre,
        String       observacionesResultado,
        LocalDate    reagendadaPara,
        LocalDateTime fechaRegistro
) {
    public static ActividadResponseDTO desde(SeguimientoActividad a) {

        String tipo = switch (a.getIdTipoActividad()) {
            case 1 -> "Visita";
            case 2 -> "Llamada";
            case 3 -> "WhatsApp";
            case 4 -> "Reunión";
            case 5 -> "Evento";
            case 6 -> "Tarea administrativa";
            default -> "Desconocido";
        };

        String resultado = switch (a.getIdResultadoActividad()) {
            case 1 -> "Pendiente";
            case 2 -> "Exitosa";
            case 3 -> "No contactado";
            case 4 -> "Rechazada";
            case 5 -> "Reagendada";
            default -> "Desconocido";
        };

        return new ActividadResponseDTO(
                a.getIdActividad(),
                a.getCiudadano() != null ? a.getCiudadano().getIdCiudadano() : null,
                a.getCiudadano() != null
                        ? a.getCiudadano().getNombre() + " " + a.getCiudadano().getApellidoPaterno()
                        : null,
                a.getPromotor().getIdPromotor(),
                a.getPromotor().getNombre() + " " + a.getPromotor().getApellidoPaterno(),
                a.getIdTipoActividad(),
                tipo,
                a.getTitulo(),
                a.getDescripcion(),
                a.getFechaProgramada(),
                a.getHoraProgramada(),
                a.getFechaRealizacion(),
                a.getIdResultadoActividad(),
                resultado,
                a.getObservacionesResultado(),
                a.getReagendadaPara(),
                a.getFechaRegistro()
        );
    }
}