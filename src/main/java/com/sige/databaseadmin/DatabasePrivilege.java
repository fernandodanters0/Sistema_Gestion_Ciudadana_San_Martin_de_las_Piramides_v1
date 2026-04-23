package com.sige.databaseadmin;

public enum DatabasePrivilege {
    READ_ONLY("Solo lectura", "SELECT"),
    OPERATOR("Operador", "SELECT, INSERT, UPDATE"),
    SUPERVISOR("Supervisor", "SELECT, INSERT, UPDATE, DELETE"),
    DEVELOPER("Desarrollador", "SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX"),
    BACKUP("Respaldo", "SELECT, LOCK TABLES, SHOW VIEW");

    private final String description;
    private final String privileges;

    DatabasePrivilege(String description, String privileges) {
        this.description = description;
        this.privileges = privileges;
    }

    public String getDescription() {
        return description;
    }

    public String getPrivileges() {
        return privileges;
    }
}