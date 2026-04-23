package com.sige.databaseadmin;

import com.sige.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/database-users")
@PreAuthorize("hasRole('ADMIN')") // Solo administradores pueden crear usuarios DB
public class DatabaseUserController {

    private final DatabaseUserService databaseUserService;

    public DatabaseUserController(DatabaseUserService databaseUserService) {
        this.databaseUserService = databaseUserService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createDatabaseUser(
            @Valid @RequestBody CreateDatabaseUserDTO dto) {
        databaseUserService.createDatabaseUser(dto);
        return ResponseEntity.ok(ApiResponse
                .ok("Usuario de base de datos creado con privilegios: " + dto.privilege().getDescription(), null));
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<ApiResponse<Void>> revokeDatabaseUser(
            @PathVariable String username,
            @RequestParam(required = false, defaultValue = "localhost") String host) {
        databaseUserService.revokeUser(username, host);
        return ResponseEntity.ok(ApiResponse.ok("Usuario de base de datos eliminado", null));
    }
}