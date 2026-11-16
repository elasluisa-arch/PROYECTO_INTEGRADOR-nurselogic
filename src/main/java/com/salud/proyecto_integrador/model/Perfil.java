package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;

@Entity
@Table(name = "perfiles")
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_perfil")
    private Integer idPerfil;

    @Column(name = "nombre_perfil", nullable = false, length = 100)
    private String nombrePerfil;

    @Column(name = "estado", length = 10)
    private String estado = "ACTIVO";

    public Perfil() {}

    public Integer getIdPerfil() { return idPerfil; }
    public void setIdPerfil(Integer idPerfil) { this.idPerfil = idPerfil; }

    public String getNombrePerfil() { return nombrePerfil; }
    public void setNombrePerfil(String nombrePerfil) { this.nombrePerfil = nombrePerfil; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
