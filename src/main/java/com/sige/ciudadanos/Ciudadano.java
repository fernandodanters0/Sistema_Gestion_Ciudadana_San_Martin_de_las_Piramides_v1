package com.sige.ciudadanos;

import com.sige.usuarios.Organizacion;
import com.sige.secciones.Seccion;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ciudadanos")
public class Ciudadano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ciudadano")
    private Integer idCiudadano;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_organizacion", nullable = false)
    private Organizacion organizacion;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "apellido_paterno", nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", length = 50)
    private String apellidoMaterno;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "curp", length = 18)
    private String curp;

    @Column(name = "telefono_principal", nullable = false, length = 10)
    private String telefonoPrincipal;

    @Column(name = "telefono_secundario", length = 10)
    private String telefonoSecundario;

    @Column(name = "correo_electronico", length = 100)
    private String correoElectronico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_seccion")
    private Seccion seccion;

    @Column(name = "consentimiento")
    private boolean consentimiento = false;

    @Column(name = "fecha_consentimiento")
    private LocalDateTime fechaConsentimiento;

    @Column(name = "id_medio_contacto")
    private Integer idMedioContacto = 5;

    @Column(name = "horario_contacto", length = 50)
    private String horarioContacto;

    @Column(name = "nivel_privacidad_datos")
    private Integer nivelPrivacidadDatos = 3;

    @Column(name = "activo")
    private boolean activo = true;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Getters y setters
    public Integer getIdCiudadano() {
        return idCiudadano;
    }

    public void setIdCiudadano(Integer id) {
        this.idCiudadano = id;
    }

    public Organizacion getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(Organizacion o) {
        this.organizacion = o;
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

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate f) {
        this.fechaNacimiento = f;
    }

    public String getCurp() {
        return curp;
    }

    public void setCurp(String c) {
        this.curp = c;
    }

    public String getTelefonoPrincipal() {
        return telefonoPrincipal;
    }

    public void setTelefonoPrincipal(String t) {
        this.telefonoPrincipal = t;
    }

    public String getTelefonoSecundario() {
        return telefonoSecundario;
    }

    public void setTelefonoSecundario(String t) {
        this.telefonoSecundario = t;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String c) {
        this.correoElectronico = c;
    }

    public Seccion getSeccion() {
        return seccion;
    }

    public void setSeccion(Seccion s) {
        this.seccion = s;
    }

    public boolean isConsentimiento() {
        return consentimiento;
    }

    public void setConsentimiento(boolean c) {
        this.consentimiento = c;
    }

    public LocalDateTime getFechaConsentimiento() {
        return fechaConsentimiento;
    }

    public void setFechaConsentimiento(LocalDateTime f) {
        this.fechaConsentimiento = f;
    }

    public Integer getIdMedioContacto() {
        return idMedioContacto;
    }

    public void setIdMedioContacto(Integer i) {
        this.idMedioContacto = i;
    }

    public String getHorarioContacto() {
        return horarioContacto;
    }

    public void setHorarioContacto(String h) {
        this.horarioContacto = h;
    }

    public Integer getNivelPrivacidadDatos() {
        return nivelPrivacidadDatos;
    }

    public void setNivelPrivacidadDatos(Integer n) {
        this.nivelPrivacidadDatos = n;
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

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
}