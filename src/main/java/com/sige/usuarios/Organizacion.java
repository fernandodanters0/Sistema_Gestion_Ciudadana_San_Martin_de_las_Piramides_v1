package com.sige.usuarios;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "organizaciones")
public class Organizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_organizacion")
    private Integer idOrganizacion;

    @Column(name = "nombre_organizacion", nullable = false, length = 150)
    private String nombreOrganizacion;

    @Column(name = "id_tipo_organizacion", nullable = false)
    private Byte idTipoOrganizacion;

    @Column(name = "partido_politico", length = 100)
    private String partidoPolitico;

    @Column(name = "localidad", nullable = false, length = 150)
    private String localidad;

    @Column(name = "contrato_inicio", nullable = false)
    private LocalDate contratoInicio;

    @Column(name = "contrato_fin")
    private LocalDate contratoFin;

    @Column(name = "contrato_activo")
    private Boolean contratoActivo = true;

    @Column(name = "configuracion", columnDefinition = "JSON")
    private String configuracion;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // Getters y setters
    public Integer getIdOrganizacion() {
        return idOrganizacion;
    }

    public void setIdOrganizacion(Integer id) {
        this.idOrganizacion = id;
    }

    public String getNombreOrganizacion() {
        return nombreOrganizacion;
    }

    public void setNombreOrganizacion(String n) {
        this.nombreOrganizacion = n;
    }

    public Byte getIdTipoOrganizacion() {
        return idTipoOrganizacion;
    }

    public void setIdTipoOrganizacion(Byte id) {
        this.idTipoOrganizacion = id;
    }

    public String getPartidoPolitico() {
        return partidoPolitico;
    }

    public void setPartidoPolitico(String p) {
        this.partidoPolitico = p;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String l) {
        this.localidad = l;
    }

    public LocalDate getContratoInicio() {
        return contratoInicio;
    }

    public void setContratoInicio(LocalDate d) {
        this.contratoInicio = d;
    }

    public LocalDate getContratoFin() {
        return contratoFin;
    }

    public void setContratoFin(LocalDate d) {
        this.contratoFin = d;
    }

    public Boolean getContratoActivo() {
        return contratoActivo;
    }

    public void setContratoActivo(Boolean b) {
        this.contratoActivo = b;
    }

    public String getConfiguracion() {
        return configuracion;
    }

    public void setConfiguracion(String c) {
        this.configuracion = c;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}