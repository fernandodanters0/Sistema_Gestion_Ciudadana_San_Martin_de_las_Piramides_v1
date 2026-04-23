package com.sige.promotores;

import com.sige.usuarios.Organizacion;
import com.sige.usuarios.Usuario;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "promotores")
public class Promotor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_promotor")
    private Integer idPromotor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "apellido_paterno", nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", length = 50)
    private String apellidoMaterno;

    @Column(name = "telefono", nullable = false, length = 10)
    private String telefono;

    @Column(name = "correo_electronico", unique = true, length = 100)
    private String correoElectronico;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "id_estatus", nullable = false)
    private Integer idEstatus = 1;

    @Column(name = "activo")
    private boolean activo = true;

    // Getter y Setter
    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Column(name = "carga_maxima_contactos")
    private Integer cargaMaximaContactos = 100;

    @Column(name = "notas_internas")
    private String notasInternas;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // Getters y setters
    public Integer getIdPromotor() {
        return idPromotor;
    }

    public void setIdPromotor(Integer id) {
        this.idPromotor = id;
    }

    public Organizacion getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(Organizacion o) {
        this.organizacion = o;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario u) {
        this.usuario = u;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String n) {
        this.nombre = n;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String a) {
        this.apellidoPaterno = a;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String a) {
        this.apellidoMaterno = a;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String t) {
        this.telefono = t;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String c) {
        this.correoElectronico = c;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate f) {
        this.fechaIngreso = f;
    }

    public Integer getIdEstatus() {
        return idEstatus;
    }

    public void setIdEstatus(Integer e) {
        this.idEstatus = e;
    }

    public Integer getCargaMaximaContactos() {
        return cargaMaximaContactos;
    }

    public void setCargaMaximaContactos(Integer c) {
        this.cargaMaximaContactos = c;
    }

    public String getNotasInternas() {
        return notasInternas;
    }

    public void setNotasInternas(String n) {
        this.notasInternas = n;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}