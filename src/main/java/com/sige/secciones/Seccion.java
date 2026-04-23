package com.sige.secciones;

import com.sige.usuarios.Organizacion;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "secciones")
public class Seccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_seccion")
    private Integer idSeccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @Column(name = "numero_seccion", nullable = false, length = 10)
    private String numeroSeccion;

    @Column(name = "comunidad", nullable = false, length = 100)
    private String comunidad;

    @Column(name = "municipio", length = 100)
    private String municipio;

    @Column(name = "distrito_local", length = 10)
    private String distritoLocal;

    @Column(name = "distrito_federal", length = 10)
    private String distritoFederal;

    @Column(name = "activo")
    private boolean activo = true;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // Getters y setters
    public Integer getIdSeccion() {
        return idSeccion;
    }

    public void setIdSeccion(Integer id) {
        this.idSeccion = id;
    }

    public Organizacion getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(Organizacion o) {
        this.organizacion = o;
    }

    public String getNumeroSeccion() {
        return numeroSeccion;
    }

    public void setNumeroSeccion(String n) {
        this.numeroSeccion = n;
    }

    public String getComunidad() {
        return comunidad;
    }

    public void setComunidad(String c) {
        this.comunidad = c;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String m) {
        this.municipio = m;
    }

    public String getDistritoLocal() {
        return distritoLocal;
    }

    public void setDistritoLocal(String d) {
        this.distritoLocal = d;
    }

    public String getDistritoFederal() {
        return distritoFederal;
    }

    public void setDistritoFederal(String d) {
        this.distritoFederal = d;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean a) {
        this.activo = a;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}