package com.salud.proyecto_integrador.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "calculo_farmacologico",
       indexes = @Index(columnList = "id_paciente,fecha_registro"))
public class CalculoFarmacologico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_calculo")
    private Integer idCalculo;

    @Column(name = "id_evaluacion", nullable = false)
    private Integer idEvaluacion;
    
    @Column(name = "id_paciente", nullable = false)
    private Integer idPaciente;

    @Column(name = "id_medicamento")
    private Integer idMedicamento;

    @Column(name = "dosis_prescrita", precision = 10, scale = 2)
    private BigDecimal dosisPrescrita;

    @Column(name = "dosis_unidad", length = 20)
    private String dosisUnidad;

    @Column(name = "volumen_ml", precision = 10, scale = 2)
    private BigDecimal volumenMl;

    @Column(name = "horas_totales", precision = 10, scale = 2)
    private BigDecimal horasTotales;

    @Column(name = "tipo_goteo", length = 10)
    private String tipoGoteo; // MACRO, MICRO

    @Column(name = "via_administracion", length = 10)
    private String viaAdministracion; // IV, IM, SC, ID

    @Column(name = "factor_goteo")
    private Byte factorGoteo;

    @Column(name = "gotas_minuto", precision = 10, scale = 2)
    private BigDecimal gotasMinuto;

    @Column(name = "microgotas_minuto", precision = 10, scale = 2)
    private BigDecimal microgotasMinuto;

    @Column(name = "resultado", length = 255)
    private String resultado;

    @Column(name = "estado", length = 10)
    private String estado;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        if (fechaRegistro == null) fechaRegistro = LocalDateTime.now();
        if (estado == null) estado = "ACTIVO";
        calcular();
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getDosisConvertidaInfo() {
        if (dosisPrescrita == null || dosisUnidad == null) return null;
        if ("g".equalsIgnoreCase(dosisUnidad)) {
            return dosisPrescrita.multiply(new BigDecimal("1000")).stripTrailingZeros().toPlainString() + " mg";
        } else if ("mg".equalsIgnoreCase(dosisUnidad)) {
            return dosisPrescrita.multiply(new BigDecimal("1000")).stripTrailingZeros().toPlainString() + " mcg";
        }
        return null;
    }

    /**
     * Calcula la tasa para el gotero seleccionado y la convierte a la otra unidad.
     * Con factor 20 se calculan gotas/minuto y se multiplican por 3;
     * con factor 60 se calculan microgotas/minuto y se dividen por 3.
     * Cada resultado se redondea a dos decimales.
     */
    public void calcular() {
        if (volumenMl != null && horasTotales != null && factorGoteo != null
                && horasTotales.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal minutosTotales = horasTotales.multiply(BigDecimal.valueOf(60));
            
            if (factorGoteo == 20) {
                gotasMinuto = volumenMl.multiply(BigDecimal.valueOf(20))
                        .divide(minutosTotales, 2, java.math.RoundingMode.HALF_UP);
                microgotasMinuto = gotasMinuto.multiply(BigDecimal.valueOf(3))
                        .setScale(2, java.math.RoundingMode.HALF_UP);
            } else {
                microgotasMinuto = volumenMl.multiply(BigDecimal.valueOf(60))
                        .divide(minutosTotales, 2, java.math.RoundingMode.HALF_UP);
                gotasMinuto = microgotasMinuto.divide(BigDecimal.valueOf(3), 2, java.math.RoundingMode.HALF_UP);
            }
            
            resultado = String.format("Goteo: %.1f gotas/min | %.1f microgotas/min",
                    gotasMinuto.doubleValue(), microgotasMinuto.doubleValue());
        }
    }

    public CalculoFarmacologico() {}

    public Integer getIdCalculo() { return idCalculo; }
    public void setIdCalculo(Integer idCalculo) { this.idCalculo = idCalculo; }

    public Integer getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(Integer idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    public Integer getIdPaciente() { return idPaciente; }
    public void setIdPaciente(Integer idPaciente) { this.idPaciente = idPaciente; }

    public Integer getIdMedicamento() { return idMedicamento; }
    public void setIdMedicamento(Integer idMedicamento) { this.idMedicamento = idMedicamento; }

    public BigDecimal getDosisPrescrita() { return dosisPrescrita; }
    public void setDosisPrescrita(BigDecimal dosisPrescrita) { this.dosisPrescrita = dosisPrescrita; }

    public String getDosisUnidad() { return dosisUnidad; }
    public void setDosisUnidad(String dosisUnidad) { this.dosisUnidad = dosisUnidad; }

    public BigDecimal getVolumenMl() { return volumenMl; }
    public void setVolumenMl(BigDecimal volumenMl) { this.volumenMl = volumenMl; }

    public BigDecimal getHorasTotales() { return horasTotales; }
    public void setHorasTotales(BigDecimal horasTotales) { this.horasTotales = horasTotales; }

    public String getTipoGoteo() { return tipoGoteo; }
    public void setTipoGoteo(String tipoGoteo) { this.tipoGoteo = tipoGoteo; }

    public String getViaAdministracion() { return viaAdministracion; }
    public void setViaAdministracion(String viaAdministracion) { this.viaAdministracion = viaAdministracion; }

    public Byte getFactorGoteo() { return factorGoteo; }
    public void setFactorGoteo(Byte factorGoteo) { this.factorGoteo = factorGoteo; }

    public BigDecimal getGotasMinuto() { return gotasMinuto; }
    public void setGotasMinuto(BigDecimal gotasMinuto) { this.gotasMinuto = gotasMinuto; }

    public BigDecimal getMicrogotasMinuto() { return microgotasMinuto; }
    public void setMicrogotasMinuto(BigDecimal microgotasMinuto) { this.microgotasMinuto = microgotasMinuto; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
