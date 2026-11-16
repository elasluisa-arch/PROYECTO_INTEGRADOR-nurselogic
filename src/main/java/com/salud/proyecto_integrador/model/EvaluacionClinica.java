package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluaciones_clinicas")
public class EvaluacionClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evaluacion")
    private Integer idEvaluacion;

    @Column(name = "id_paciente", nullable = false)
    private Integer idPaciente;

    // NUEVO v2: registra quién hizo la evaluación
    @Column(name = "id_usuario")
    private Integer idUsuario;

    // NUEVO v2: campos clínicos solicitados por el cliente
    @Column(name = "motivo_consulta", columnDefinition = "TEXT")
    private String motivoConsulta;

    @Column(name = "diagnostico", columnDefinition = "TEXT")
    private String diagnostico;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    // ── Signos vitales (ya existían) ──
    @Column(name = "temperatura", precision = 4, scale = 1)
    private BigDecimal temperatura;

    @Column(name = "presion_sistolica")
    private Short presionSistolica;

    @Column(name = "presion_diastolica")
    private Short presionDiastolica;

    @Column(name = "frecuencia_cardiaca")
    private Short frecuenciaCardiaca;

    @Column(name = "frecuencia_respiratoria")
    private Short frecuenciaRespiratoria;

    @Column(name = "saturacion_oxigeno", precision = 5, scale = 2)
    private BigDecimal saturacionOxigeno;

    @Column(name = "glicemia", precision = 6, scale = 2)
    private BigDecimal glicemia;

    // ── Antropometría (ya existían) ──
    @Column(name = "peso", precision = 5, scale = 2)
    private BigDecimal peso;

    @Column(name = "estatura", precision = 4, scale = 2)
    private BigDecimal estatura;

    @Column(name = "imc", precision = 5, scale = 2)
    private BigDecimal imc;

    @Column(name = "clasificacion_imc", length = 50)
    private String clasificacionImc;

    // ── Escala de Glasgow (ya existían) ──
    @Column(name = "ocular")
    private Byte ocular;

    @Column(name = "verbal")
    private Byte verbal;

    @Column(name = "motora")
    private Byte motora;

    @Column(name = "total_glasgow")
    private Byte totalGlasgow;

    @Column(name = "clasificacion_glasgow", length = 50)
    private String clasificacionGlasgow;

    @Column(name = "estado", length = 10)
    private String estado;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        if (fechaRegistro == null) fechaRegistro = LocalDateTime.now();
        if (estado == null) estado = "ACTIVO";
        calcularImc();
        calcularGlasgow();
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    /** Calcula el IMC automáticamente: peso / estatura² */
    public void calcularImc() {
        if (peso != null && estatura != null && estatura.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal estaturaCuadrada = estatura.multiply(estatura);
            imc = peso.divide(estaturaCuadrada, 2, java.math.RoundingMode.HALF_UP);
            clasificacionImc = clasificarImc(imc.doubleValue());
        }
    }

    private String clasificarImc(double imc) {
        if (imc < 18.5) return "Bajo peso";
        if (imc < 25.0) return "Normal";
        if (imc < 30.0) return "Sobrepeso";
        if (imc < 35.0) return "Obesidad I";
        if (imc < 40.0) return "Obesidad II";
        return "Obesidad III";
    }

    /** Calcula la escala de Glasgow automáticamente */
    public void calcularGlasgow() {
        if (ocular != null && verbal != null && motora != null) {
            totalGlasgow = (byte) (ocular + verbal + motora);
            clasificacionGlasgow = clasificarGlasgow(totalGlasgow);
        }
    }

    private String clasificarGlasgow(int total) {
        if (total >= 13) return "Leve";
        if (total >= 9)  return "Moderado";
        return "Grave";
    }

    public String getColorGlasgow() {
        if ("Leve".equals(clasificacionGlasgow)) return "#22c55e"; // green
        if ("Moderado".equals(clasificacionGlasgow)) return "#eab308"; // yellow
        if ("Grave".equals(clasificacionGlasgow)) return "#ef4444"; // red
        return "#64748b";
    }

    public String getColorImc() {
        if ("Normal".equals(clasificacionImc)) return "#22c55e";
        if ("Sobrepeso".equals(clasificacionImc) || "Bajo peso".equals(clasificacionImc)) return "#eab308";
        return "#ef4444"; // Obesidad
    }

    public EvaluacionClinica() {}

    // ── Getters y Setters ──────────────────────────

    public Integer getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(Integer idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    public Integer getIdPaciente() { return idPaciente; }
    public void setIdPaciente(Integer idPaciente) { this.idPaciente = idPaciente; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getMotivoConsulta() { return motivoConsulta; }
    public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public BigDecimal getTemperatura() { return temperatura; }
    public void setTemperatura(BigDecimal temperatura) { this.temperatura = temperatura; }

    public Short getPresionSistolica() { return presionSistolica; }
    public void setPresionSistolica(Short presionSistolica) { this.presionSistolica = presionSistolica; }

    public Short getPresionDiastolica() { return presionDiastolica; }
    public void setPresionDiastolica(Short presionDiastolica) { this.presionDiastolica = presionDiastolica; }

    public Short getFrecuenciaCardiaca() { return frecuenciaCardiaca; }
    public void setFrecuenciaCardiaca(Short frecuenciaCardiaca) { this.frecuenciaCardiaca = frecuenciaCardiaca; }

    public Short getFrecuenciaRespiratoria() { return frecuenciaRespiratoria; }
    public void setFrecuenciaRespiratoria(Short frecuenciaRespiratoria) { this.frecuenciaRespiratoria = frecuenciaRespiratoria; }

    public BigDecimal getSaturacionOxigeno() { return saturacionOxigeno; }
    public void setSaturacionOxigeno(BigDecimal saturacionOxigeno) { this.saturacionOxigeno = saturacionOxigeno; }

    public BigDecimal getGlicemia() { return glicemia; }
    public void setGlicemia(BigDecimal glicemia) { this.glicemia = glicemia; }

    public BigDecimal getPeso() { return peso; }
    public void setPeso(BigDecimal peso) { this.peso = peso; }

    public BigDecimal getEstatura() { return estatura; }
    public void setEstatura(BigDecimal estatura) { this.estatura = estatura; }

    public BigDecimal getImc() { return imc; }
    public void setImc(BigDecimal imc) { this.imc = imc; }

    public String getClasificacionImc() { return clasificacionImc; }
    public void setClasificacionImc(String clasificacionImc) { this.clasificacionImc = clasificacionImc; }

    public Byte getOcular() { return ocular; }
    public void setOcular(Byte ocular) { this.ocular = ocular; }

    public Byte getVerbal() { return verbal; }
    public void setVerbal(Byte verbal) { this.verbal = verbal; }

    public Byte getMotora() { return motora; }
    public void setMotora(Byte motora) { this.motora = motora; }

    public Byte getTotalGlasgow() { return totalGlasgow; }
    public void setTotalGlasgow(Byte totalGlasgow) { this.totalGlasgow = totalGlasgow; }

    public String getClasificacionGlasgow() { return clasificacionGlasgow; }
    public void setClasificacionGlasgow(String clasificacionGlasgow) { this.clasificacionGlasgow = clasificacionGlasgow; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
