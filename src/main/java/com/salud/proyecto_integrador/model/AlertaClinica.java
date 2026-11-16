package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "alertas_clinicas")
public class AlertaClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Long idAlerta;

    @Column(name = "id_evaluacion", nullable = false)
    private Integer idEvaluacion;

    @Column(name = "id_parametro")
    private Integer idParametro;

    @Column(name = "codigo_parametro", length = 30)
    private String codigoParametro;

    @Column(name = "valor", precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "nivel", length = 20)
    private String nivel;

    @Column(name = "mensaje", length = 255)
    private String mensaje;

    @Column(name = "color_hex", length = 7)
    private String colorHex;

    @Column(name = "estado", length = 10)
    private String estado;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        if (fechaRegistro == null) fechaRegistro = LocalDateTime.now();
        if (estado == null) estado = "ACTIVO";
        asignarColor();
    }

    private void asignarColor() {
        if (nivel == null) return;
        switch (nivel) {
            case "NORMAL"   -> colorHex = "#28a745";
            case "LEVE", "Hipoxia Leve"     -> colorHex = "#ffc107";
            case "MODERADO" -> colorHex = "#fd7e14";
            case "SEVERO", "Fiebre", "Hipotermia", "Bradicardia", "Taquicardia", "Hipoxia Severa", "Hipoglucemia", "Hiperglucemia"   -> colorHex = "#dc3545";
            default         -> colorHex = "#6c757d";
        }
    }

    public AlertaClinica() {}

    public Long getIdAlerta() { return idAlerta; }
    public void setIdAlerta(Long idAlerta) { this.idAlerta = idAlerta; }

    public Integer getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(Integer idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    public Integer getIdParametro() { return idParametro; }
    public void setIdParametro(Integer idParametro) { this.idParametro = idParametro; }

    public String getCodigoParametro() { return codigoParametro; }
    public void setCodigoParametro(String codigoParametro) { this.codigoParametro = codigoParametro; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}

