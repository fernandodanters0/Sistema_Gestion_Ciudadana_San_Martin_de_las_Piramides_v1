package com.sige.actividades;

import com.sige.ciudadanos.Ciudadano;
import com.sige.promotores.Promotor;
import com.sige.usuarios.Usuario;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "seguimiento_actividades")
public class SeguimientoActividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_actividad")
    private Integer idActividad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ciudadano")
    private Ciudadano ciudadano;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_promotor", nullable = false)
    private Promotor promotor;

    @Column(name = "id_tipo_actividad", nullable = false)
    private Integer idTipoActividad;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "fecha_programada", nullable = false)
    private LocalDate fechaProgramada;

    @Column(name = "hora_programada")
    private LocalTime horaProgramada;

    @Column(name = "fecha_realizacion")
    private LocalDate fechaRealizacion;

    @Column(name = "id_resultado_actividad", nullable = false)
    private Integer idResultadoActividad = 1;

    @Column(name = "observaciones_resultado")
    private String observacionesResultado;

    @Column(name = "reagendada_para")
    private LocalDate reagendadaPara;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_registrado_por")
    private Usuario registradoPor;

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // Getters y setters
    public Integer getIdActividad() {
        return idActividad;
    }

    public void setIdActividad(Integer id) {
        this.idActividad = id;
    }

    public Ciudadano getCiudadano() {
        return ciudadano;
    }

    public void setCiudadano(Ciudadano c) {
        this.ciudadano = c;
    }

    public Promotor getPromotor() {
        return promotor;
    }

    public void setPromotor(Promotor p) {
        this.promotor = p;
    }

    public Integer getIdTipoActividad() {
        return idTipoActividad;
    }

    public void setIdTipoActividad(Integer i) {
        this.idTipoActividad = i;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String t) {
        this.titulo = t;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String d) {
        this.descripcion = d;
    }

    public LocalDate getFechaProgramada() {
        return fechaProgramada;
    }

    public void setFechaProgramada(LocalDate f) {
        this.fechaProgramada = f;
    }

    public LocalTime getHoraProgramada() {
        return horaProgramada;
    }

    public void setHoraProgramada(LocalTime h) {
        this.horaProgramada = h;
    }

    public LocalDate getFechaRealizacion() {
        return fechaRealizacion;
    }

    public void setFechaRealizacion(LocalDate f) {
        this.fechaRealizacion = f;
    }

    public Integer getIdResultadoActividad() {
        return idResultadoActividad;
    }

    public void setIdResultadoActividad(Integer i) {
        this.idResultadoActividad = i;
    }

    public String getObservacionesResultado() {
        return observacionesResultado;
    }

    public void setObservacionesResultado(String o) {
        this.observacionesResultado = o;
    }

    public LocalDate getReagendadaPara() {
        return reagendadaPara;
    }

    public void setReagendadaPara(LocalDate r) {
        this.reagendadaPara = r;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public Usuario getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Usuario u) {
        this.registradoPor = u;
    }
}