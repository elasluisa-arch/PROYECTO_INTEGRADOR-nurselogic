package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "parametros_alerta")
public class ParametrosVitales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_parametro")
    private Integer idParametro;

    @Column(name = "codigo", unique = true, nullable = false, length = 30)
    private String codigo;

    @Column(name = "nombre", length = 80)
    private String nombre;

    @Column(name = "unidad", length = 20)
    private String unidad;

    @Column(name = "min_normal", precision = 10, scale = 2)
    private BigDecimal minNormal;

    @Column(name = "max_normal", precision = 10, scale = 2)
    private BigDecimal maxNormal;

    @Column(name = "min_leve", precision = 10, scale = 2)
    private BigDecimal minLeve;

    @Column(name = "max_leve", precision = 10, scale = 2)
    private BigDecimal maxLeve;

    @Column(name = "min_moderado", precision = 10, scale = 2)
    private BigDecimal minModerado;

    @Column(name = "max_moderado", precision = 10, scale = 2)
    private BigDecimal maxModerado;

    @Column(name = "min_severo", precision = 10, scale = 2)
    private BigDecimal minSevero;

    @Column(name = "max_severo", precision = 10, scale = 2)
    private BigDecimal maxSevero;

    @Column(name = "activo")
    private Byte activo;

    @Column(name = "estado", length = 10)
    private String estado;

    @PrePersist
    protected void onCreate() {
        if (estado == null) estado = "ACTIVO";
        if (activo == null) activo = 1;
    }

    public ParametrosVitales() {}

    public Integer getIdParametro() { return idParametro; }
    public void setIdParametro(Integer idParametro) { this.idParametro = idParametro; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public BigDecimal getMinNormal() { return minNormal; }
    public void setMinNormal(BigDecimal minNormal) { this.minNormal = minNormal; }

    public BigDecimal getMaxNormal() { return maxNormal; }
    public void setMaxNormal(BigDecimal maxNormal) { this.maxNormal = maxNormal; }

    public BigDecimal getMinLeve() { return minLeve; }
    public void setMinLeve(BigDecimal minLeve) { this.minLeve = minLeve; }

    public BigDecimal getMaxLeve() { return maxLeve; }
    public void setMaxLeve(BigDecimal maxLeve) { this.maxLeve = maxLeve; }

    public BigDecimal getMinModerado() { return minModerado; }
    public void setMinModerado(BigDecimal minModerado) { this.minModerado = minModerado; }

    public BigDecimal getMaxModerado() { return maxModerado; }
    public void setMaxModerado(BigDecimal maxModerado) { this.maxModerado = maxModerado; }

    public BigDecimal getMinSevero() { return minSevero; }
    public void setMinSevero(BigDecimal minSevero) { this.minSevero = minSevero; }

    public BigDecimal getMaxSevero() { return maxSevero; }
    public void setMaxSevero(BigDecimal maxSevero) { this.maxSevero = maxSevero; }

    public Byte getActivo() { return activo; }
    public void setActivo(Byte activo) { this.activo = activo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    /**
     * Evalúa el nivel de alerta para un valor dado.
     * Retorna: "NORMAL", "LEVE", "MODERADO", "SEVERO" o null si no hay parámetro.
     */
    public String evaluarNivel(BigDecimal valor) {
        if (valor == null) return null;
        if (maxNormal != null && minNormal != null &&
                valor.compareTo(minNormal) >= 0 && valor.compareTo(maxNormal) <= 0) {
            return "NORMAL";
        }
        if (maxLeve != null && minLeve != null &&
                valor.compareTo(minLeve) >= 0 && valor.compareTo(maxLeve) <= 0) {
            return "LEVE";
        }
        if (maxModerado != null && minModerado != null &&
                valor.compareTo(minModerado) >= 0 && valor.compareTo(maxModerado) <= 0) {
            return "MODERADO";
        }
        return "SEVERO";
    }
}
