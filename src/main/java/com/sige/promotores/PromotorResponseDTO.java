package com.sige.promotores;

import java.time.LocalDate;

public record PromotorResponseDTO(
        Integer idPromotor,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String nombreCompleto,
        String telefono,
        String correoElectronico,
        LocalDate fechaIngreso,
        Integer idEstatus,
        Integer cargaMaximaContactos,
        String notasInternas,
        boolean activo,  // ← Añadir este campo
        Integer idUsuario,
        String nombreUsuario
) {
    public static PromotorResponseDTO desde(Promotor p) {
        return new PromotorResponseDTO(
                p.getIdPromotor(),
                p.getNombre(),
                p.getApellidoPaterno(),
                p.getApellidoMaterno(),
                p.getNombre() + " " + p.getApellidoPaterno() +
                        (p.getApellidoMaterno() != null ? " " + p.getApellidoMaterno() : ""),
                p.getTelefono(),
                p.getCorreoElectronico(),
                p.getFechaIngreso(),
                p.getIdEstatus(),
                p.getCargaMaximaContactos(),
                p.getNotasInternas(),
                p.isActivo(),  // ← Añadir aquí
                p.getUsuario() != null ? p.getUsuario().getIdUsuario() : null,
                p.getUsuario() != null ? p.getUsuario().getNombreUsuario() : null
        );
    }
}