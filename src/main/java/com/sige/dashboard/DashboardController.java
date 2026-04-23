package com.sige.dashboard;

import com.sige.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponseDTO>> obtener(
            @RequestParam Integer idOrganizacion) {
        return ResponseEntity.ok(
                ApiResponse.ok("Métricas del dashboard", service.obtener(idOrganizacion)));
    }
}