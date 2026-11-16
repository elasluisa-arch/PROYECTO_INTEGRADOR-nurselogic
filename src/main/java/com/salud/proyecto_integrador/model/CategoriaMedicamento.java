package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias_medicamento")
public class CategoriaMedicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Integer idCategoria;

    @Column(name = "nombre", nullable = false, length = 100, unique = true)
    private String nombre;

    @Column(name = "estado", length = 10)
    private String estado;

    @PrePersist
    protected void onCreate() {
        if (estado == null) estado = "ACTIVO";
    }

    public CategoriaMedicamento() {}

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
