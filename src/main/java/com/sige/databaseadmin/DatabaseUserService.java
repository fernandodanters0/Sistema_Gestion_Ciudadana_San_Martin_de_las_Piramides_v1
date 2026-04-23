package com.sige.databaseadmin;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

@Service
public class DatabaseUserService {

    // JdbcTemplate normal (sige_dev) para operaciones normales
    private final JdbcTemplate jdbcTemplate;

    // JdbcTemplate ADMIN (sige_admin) solo para crear usuarios
    private final JdbcTemplate adminJdbcTemplate;

    @Value("${db.database.name:sige_gestion_ciudadana}")
    private String databaseName;

    public DatabaseUserService(
            JdbcTemplate jdbcTemplate,
            @Qualifier("adminJdbcTemplate") JdbcTemplate adminJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.adminJdbcTemplate = adminJdbcTemplate;
    }

    @Transactional
    public void createDatabaseUser(CreateDatabaseUserDTO dto) {
        String host = dto.host() != null ? dto.host() : "localhost";
        String fullUsername = String.format("'%s'@'%s'", dto.username(), host);

        // Usar el adminJdbcTemplate para operaciones de administración
        try {
            // 1. Crear usuario
            String createSQL = String.format(
                    "CREATE USER IF NOT EXISTS %s IDENTIFIED BY '%s'",
                    fullUsername, dto.password());
            adminJdbcTemplate.execute(createSQL);

            // 2. Otorgar privilegios según el tipo
            String grantSQL = String.format(
                    "GRANT %s ON %s.* TO %s",
                    dto.privilege().getPrivileges(),
                    databaseName,
                    fullUsername);
            adminJdbcTemplate.execute(grantSQL);

            // 3. Aplicar cambios
            adminJdbcTemplate.execute("FLUSH PRIVILEGES");

        } catch (Exception e) {
            throw new RuntimeException("Error al crear usuario de BD: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void revokeUser(String username, String host) {
        String hostActual = host != null ? host : "localhost";
        String dropSQL = String.format("DROP USER IF EXISTS '%s'@'%s'", username, hostActual);
        adminJdbcTemplate.execute(dropSQL);
        adminJdbcTemplate.execute("FLUSH PRIVILEGES");
    }
}