package com.sige.databaseadmin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDatabaseUserDTO(
        @NotBlank String username,
        @NotBlank String password,
        @NotNull DatabasePrivilege privilege,
        String host // opcional, por defecto 'localhost'
) {
}