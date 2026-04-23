package com.sige.ciudadanos;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CiudadanoResponseDTO(
        Integer      idCiudadano,
        String       nombre,
        String       apellidoPaterno,
        String       apellidoMaterno,
        String       nombreCompleto,
        LocalDate    fechaNacimiento,
        String       curp,
        String       telefonoPrincipal,
        String       telefonoSecundario,
        String       correoElectronico,
        Integer      idSeccion,
        String       comunidad,
        boolean      consentimiento,
        LocalDateTime fechaConsentimiento,
        Integer      idMedioContacto,
        String       horarioContacto,
        Integer      nivelPrivacidadDatos,
        boolean      activo,
        LocalDateTime fechaRegistro
) {
    public static CiudadanoResponseDTO desde(Ciudadano c) {
        return new CiudadanoResponseDTO(
                c.getIdCiudadano(),
                c.getNombre(),
                c.getApellidoPaterno(),
                c.getApellidoMaterno(),
                c.getNombre() + " " + c.getApellidoPaterno()
                        + (c.getApellidoMaterno() != null ? " " + c.getApellidoMaterno() : ""),
                c.getFechaNacimiento(),
                c.getCurp(),
                c.getTelefonoPrincipal(),
                c.getTelefonoSecundario(),
                c.getCorreoElectronico(),
                c.getSeccion() != null ? c.getSeccion().getIdSeccion() : null,
                c.getSeccion() != null ? c.getSeccion().getComunidad() : null,
                c.isConsentimiento(),
                c.getFechaConsentimiento(),
                c.getIdMedioContacto(),
                c.getHorarioContacto(),
                c.getNivelPrivacidadDatos(),
                c.isActivo(),
                c.getFechaRegistro()
        );
    }
}