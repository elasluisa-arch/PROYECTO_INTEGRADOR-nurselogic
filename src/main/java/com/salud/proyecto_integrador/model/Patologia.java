package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;

@Entity
@Table(name = "patologias")
public class Patologia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_patologia")
    private Integer idPatologia;

    @Column(name = "tipo", nullable = false)
    private String tipo; // ENFERMEDAD, ALERGIA

    @Column(name = "codigo_cie", length = 10)
    private String codigoCie;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "estado", length = 10)
    private String estado;

    @PrePersist
    protected void onCreate() {
        if (estado == null) estado = "ACTIVO";
    }

    public Patologia() {}

    public Integer getIdPatologia() { return idPatologia; }
    public void setIdPatologia(Integer idPatologia) { this.idPatologia = idPatologia; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCodigoCie() { return codigoCie; }
    public void setCodigoCie(String codigoCie) { this.codigoCie = codigoCie; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
