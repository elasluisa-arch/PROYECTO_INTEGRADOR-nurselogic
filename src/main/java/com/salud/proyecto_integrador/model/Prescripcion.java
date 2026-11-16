package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;

/**
 * Prescripcion — Tabla nueva v2
 *
 * Una evaluación clínica puede tener VARIOS medicamentos prescritos.
 * Registra: medicamento, dosis, vía de administración, frecuencia y duración de cada prescripción.
 *
 * Ejemplo:
 *  Evaluación #1 → Enalapril 10mg cada 12h por 30 días (Oral)
 *  Evaluación #1 → Paracetamol 500mg cada 8h por 5 días (Oral)
 */
@Entity
@Table(name = "prescripciones")
public class Prescripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prescripcion")
    private Integer idPrescripcion;

    /** Evaluación clínica a la que pertenece esta prescripción */
    @Column(name = "id_evaluacion", nullable = false)
    private Integer idEvaluacion;

    /** Medicamento prescrito */
    @Column(name = "id_medicamento", nullable = false)
    private Integer idMedicamento;

    /** Cantidad a administrar. Ej: "500mg", "1 ampolla", "2 tabletas" */
    @Column(name = "dosis", nullable = false, length = 50)
    private String dosis;

    /** Vía por la que se administra. Ej: "IV", "IM", "Oral", "SC" */
    @Column(name = "via_administracion", length = 10)
    private String viaAdministracion;

    /** Intervalo de administración. Ej: "Cada 8 horas", "Cada 12 horas", "Una vez al día" */
    @Column(name = "frecuencia", nullable = false, length = 50)
    private String frecuencia;

    /** Cuántos días se administra el medicamento */
    @Column(name = "duracion_dias")
    private Integer duracionDias;

    /** Notas adicionales del médico */
    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "estado", length = 10)
    private String estado;

    @PrePersist
    protected void onCreate() {
        if (estado == null) estado = "ACTIVO";
    }

    public Prescripcion() {}

    // ── Getters y Setters ──────────────────────────

    public Integer getIdPrescripcion() { return idPrescripcion; }
    public void setIdPrescripcion(Integer idPrescripcion) { this.idPrescripcion = idPrescripcion; }

    public Integer getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(Integer idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    public Integer getIdMedicamento() { return idMedicamento; }
    public void setIdMedicamento(Integer idMedicamento) { this.idMedicamento = idMedicamento; }

    public String getDosis() { return dosis; }
    public void setDosis(String dosis) { this.dosis = dosis; }

    public String getViaAdministracion() { return viaAdministracion; }
    public void setViaAdministracion(String viaAdministracion) { this.viaAdministracion = viaAdministracion; }

    public String getFrecuencia() { return frecuencia; }
    public void setFrecuencia(String frecuencia) { this.frecuencia = frecuencia; }

    public Integer getDuracionDias() { return duracionDias; }
    public void setDuracionDias(Integer duracionDias) { this.duracionDias = duracionDias; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    /** Texto resumen para mostrar en pantalla */
    public String getResumen() {
        String texto = dosis + " — " + frecuencia;
        if (duracionDias != null) texto += " por " + duracionDias + " días";
        return texto;
    }
}