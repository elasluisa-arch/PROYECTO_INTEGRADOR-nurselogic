package com.salud.proyecto_integrador.validator;

public class DosisParseada {
    private final double valor;
    private final String unidad;

    public DosisParseada(double valor, String unidad) {
        this.valor = valor;
        this.unidad = unidad;
    }

    public double getValor() { return valor; }
    public String getUnidad() { return unidad; }
}