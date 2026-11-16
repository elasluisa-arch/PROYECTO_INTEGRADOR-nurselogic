package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_perfil", nullable = false)
    private Perfil perfil;

    @Column(name = "usuario", nullable = false, unique = true, length = 50)
    private String usuario;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "nombre_completo", length = 100)
    private String nombreCompleto;

    @Column(name = "estado", length = 10)
    private String estado; // ACTIVO, INACTIVO

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    // ── Seguridad: bloqueo por intentos fallidos ──────────────
    /** Contador de intentos fallidos consecutivos (se resetea al login correcto) */
    @Column(name = "intentos_fallidos")
    private Integer intentosFallidos = 0;

    /** Fecha/hora hasta la que la cuenta está bloqueada. NULL = sin bloqueo. */
    @Column(name = "bloqueado_hasta")
    private LocalDateTime bloqueadoHasta;

    /** Timestamp del último intento fallido */
    @Column(name = "ultima_vez_fallido")
    private LocalDateTime ultimaVezFallido;

    @PrePersist
    protected void onCreate() {
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now();
        if (estado == null) estado = "ACTIVO";
        if (intentosFallidos == null) intentosFallidos = 0;
    }

    public Usuario() {}

    // ── Getters y Setters básicos ──────────────────────────────

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    // ── Getters y Setters de seguridad ─────────────────────────

    public Integer getIntentosFallidos() { return intentosFallidos != null ? intentosFallidos : 0; }
    public void setIntentosFallidos(Integer intentosFallidos) { this.intentosFallidos = intentosFallidos; }

    public LocalDateTime getBloqueadoHasta() { return bloqueadoHasta; }
    public void setBloqueadoHasta(LocalDateTime bloqueadoHasta) { this.bloqueadoHasta = bloqueadoHasta; }

    public LocalDateTime getUltimaVezFallido() { return ultimaVezFallido; }
    public void setUltimaVezFallido(LocalDateTime ultimaVezFallido) { this.ultimaVezFallido = ultimaVezFallido; }

    // ── Método de utilidad ─────────────────────────────────────

    /** Devuelve true si la cuenta está actualmente bloqueada */
    public boolean estaBloqueado() {
        return bloqueadoHasta != null && LocalDateTime.now().isBefore(bloqueadoHasta);
    }
}