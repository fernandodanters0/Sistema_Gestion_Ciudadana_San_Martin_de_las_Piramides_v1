package com.sige.usuarios;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "roles")
@Getter
@Setter
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Integer idRol;

    @Column(name = "nombre_rol", unique = true, nullable = false, length = 50)
    private String nombreRol;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "nivel_acceso", nullable = false)
    private Byte nivelAcceso;

    @Column(name = "permisos", columnDefinition = "JSON")
    private String permisos;

    public void setIdRol(Integer idRol) {
        this.idRol = idRol;
    }
    // En tu clase Rol.java (verifica que existe este método)
    public String getNombreRol() {
        return nombreRol; // o como se llame el campo
    }
}