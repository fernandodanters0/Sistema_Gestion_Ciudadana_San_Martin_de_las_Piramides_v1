package com.sige.dashboard;

import com.sige.ciudadanos.CiudadanoRepository;
import com.sige.promotores.PromotorRepository;
import com.sige.usuarios.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final UsuarioRepository   usuarioRepo;
    private final CiudadanoRepository ciudadanoRepo;
    private final PromotorRepository  promotorRepo;

    public DashboardService(UsuarioRepository usuarioRepo,
                            CiudadanoRepository ciudadanoRepo,
                            PromotorRepository promotorRepo) {
        this.usuarioRepo   = usuarioRepo;
        this.ciudadanoRepo = ciudadanoRepo;
        this.promotorRepo  = promotorRepo;
    }

    public DashboardResponseDTO obtener(Integer idOrganizacion) {
        return new DashboardResponseDTO(
                ciudadanoRepo.countByOrganizacionIdOrganizacion(idOrganizacion),
                promotorRepo.countByOrganizacionIdOrganizacion(idOrganizacion),
                promotorRepo.countByOrganizacionIdOrganizacionAndIdEstatus(
                        idOrganizacion, 1),
                usuarioRepo.findByOrganizacionIdOrganizacion(idOrganizacion).size(),
                usuarioRepo.findByOrganizacionIdOrganizacion(idOrganizacion)
                        .stream().filter(u -> u.isActivo()).count()
        );
    }
}