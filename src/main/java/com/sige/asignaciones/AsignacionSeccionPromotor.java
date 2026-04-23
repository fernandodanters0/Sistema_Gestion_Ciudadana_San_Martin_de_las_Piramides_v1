package com.sige.asignaciones;

import com.sige.promotores.Promotor;
import com.sige.secciones.Seccion;
import com.sige.usuarios.Usuario;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "asignacion_secciones_promotor")
public class AsignacionSeccionPromotor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    private Integer idAsignacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_promotor", nullable = false)
    private Promotor promotor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_seccion", nullable = false)
    private Seccion seccion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "activo")
    private boolean activo = true;

    @Column(name = "motivo")
    private String motivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_asignado_por", nullable = false)
    private Usuario asignadoPor;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // Getters y setters
    public Integer getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(Integer id) {
        this.idAsignacion = id;
    }

    public Promotor getPromotor() {
        return promotor;
    }

    public void setPromotor(Promotor p) {
        this.promotor = p;
    }

    public Seccion getSeccion() {
        return seccion;
    }

    public void setSeccion(Seccion s) {
        this.seccion = s;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate f) {
        this.fechaInicio = f;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate f) {
        this.fechaFin = f;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean a) {
        this.activo = a;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String m) {
        this.motivo = m;
    }

    public Usuario getAsignadoPor() {
        return asignadoPor;
    }

    public void setAsignadoPor(Usuario u) {
        this.asignadoPor = u;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}