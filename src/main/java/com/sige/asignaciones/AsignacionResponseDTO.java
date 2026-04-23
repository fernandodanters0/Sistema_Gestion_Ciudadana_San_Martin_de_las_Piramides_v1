package com.sige.asignaciones;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AsignacionResponseDTO(
        Integer      idAsignacion,
        Integer      idPromotor,
        String       nombrePromotor,
        Integer      idSeccion,
        String       numeroSeccion,
        String       comunidad,
        LocalDate    fechaInicio,
        LocalDate    fechaFin,
        boolean      activo,
        String       motivo,
        String       asignadoPor,
        LocalDateTime fechaRegistro
) {
    public static AsignacionResponseDTO desde(AsignacionSeccionPromotor a) {
        return new AsignacionResponseDTO(
                a.getIdAsignacion(),
                a.getPromotor().getIdPromotor(),
                a.getPromotor().getNombre() + " " + a.getPromotor().getApellidoPaterno(),
                a.getSeccion().getIdSeccion(),
                a.getSeccion().getNumeroSeccion(),
                a.getSeccion().getComunidad(),
                a.getFechaInicio(),
                a.getFechaFin(),
                a.isActivo(),
                a.getMotivo(),
                a.getAsignadoPor().getNombreCompleto(),
                a.getFechaRegistro()
        );
    }
}