package com.sige.dashboard;

public record DashboardResponseDTO(
        long totalCiudadanos,
        long totalPromotores,
        long promotoresActivos,
        long totalUsuarios,
        long usuariosActivos
) {}