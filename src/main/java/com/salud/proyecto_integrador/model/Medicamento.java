package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "medicamentos")
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medicamento")
    private Integer idMedicamento;

    @Column(name = "codigo", length = 50, unique = true, nullable = false)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "principio_activo", length = 150)
    private String principioActivo;

    @Column(name = "concentracion", length = 50)
    private String concentracion;

    @Column(name = "forma_farmaceutica", length = 50)
    private String formaFarmaceutica;

    @Column(name = "via_administracion", length = 10)
    private String viaAdministracion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria")
    private CategoriaMedicamento categoria;

    @Column(name = "stock")
    private Integer stock;

    @Column(name = "estado", length = 10)
    private String estado;

    @Column(name = "requiere_dilucion")
    private Boolean requiereDilucion;

    @Column(name = "dosis_min_mgkg", precision = 8, scale = 3)
    private BigDecimal dosisMinMgkg;

    @Column(name = "dosis_max_mgkg", precision = 8, scale = 3)
    private BigDecimal dosisMaxMgkg;

    @Column(name = "dosis_max_absoluta", precision = 10, scale = 2)
    private BigDecimal dosisMaxAbsoluta;

    @PrePersist
    protected void onCreate() {
        if (estado == null) estado = "ACTIVO";
        if (requiereDilucion == null) requiereDilucion = false;
    }

    public Medicamento() {}

    public Integer getIdMedicamento() { return idMedicamento; }
    public void setIdMedicamento(Integer idMedicamento) { this.idMedicamento = idMedicamento; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPrincipioActivo() { return principioActivo; }
    public void setPrincipioActivo(String principioActivo) { this.principioActivo = principioActivo; }

    public String getConcentracion() { return concentracion; }
    public void setConcentracion(String concentracion) { this.concentracion = concentracion; }

    public String getFormaFarmaceutica() { return formaFarmaceutica; }
    public void setFormaFarmaceutica(String formaFarmaceutica) { this.formaFarmaceutica = formaFarmaceutica; }

    public String getViaAdministracion() { return viaAdministracion; }
    public void setViaAdministracion(String viaAdministracion) { this.viaAdministracion = viaAdministracion; }

    public CategoriaMedicamento getCategoria() { return categoria; }
    public void setCategoria(CategoriaMedicamento categoria) { this.categoria = categoria; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Boolean getRequiereDilucion() { return requiereDilucion; }
    public void setRequiereDilucion(Boolean requiereDilucion) { this.requiereDilucion = requiereDilucion; }

    public BigDecimal getDosisMinMgkg() { return dosisMinMgkg; }
    public void setDosisMinMgkg(BigDecimal dosisMinMgkg) { this.dosisMinMgkg = dosisMinMgkg; }

    public BigDecimal getDosisMaxMgkg() { return dosisMaxMgkg; }
    public void setDosisMaxMgkg(BigDecimal dosisMaxMgkg) { this.dosisMaxMgkg = dosisMaxMgkg; }

    public BigDecimal getDosisMaxAbsoluta() { return dosisMaxAbsoluta; }
    public void setDosisMaxAbsoluta(BigDecimal dosisMaxAbsoluta) { this.dosisMaxAbsoluta = dosisMaxAbsoluta; }

    public String getDescripcionCompleta() {
        String desc = nombre;
        if (concentracion != null && !concentracion.isEmpty()) {
            desc += " " + concentracion;
        }
        if (formaFarmaceutica != null && !formaFarmaceutica.isEmpty()) {
            desc += " (" + formaFarmaceutica + ")";
        }
        return desc;
    }
}