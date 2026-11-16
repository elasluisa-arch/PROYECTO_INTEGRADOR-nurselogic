package com.salud.proyecto_integrador.model;

public class RangoDosis {
    private String unidad;
    private double dosisMinima;
    private double dosisMaxima;
    private String viaAdministracion; // null = aplica a todas las vías

    public RangoDosis(String unidad, double dosisMinima, double dosisMaxima, String viaAdministracion) {
        this.unidad = unidad;
        this.dosisMinima = dosisMinima;
        this.dosisMaxima = dosisMaxima;
        this.viaAdministracion = viaAdministracion;
    }

    public String getUnidad() { return unidad; }
    public double getDosisMinima() { return dosisMinima; }
    public double getDosisMaxima() { return dosisMaxima; }
    public String getViaAdministracion() { return viaAdministracion; }
}