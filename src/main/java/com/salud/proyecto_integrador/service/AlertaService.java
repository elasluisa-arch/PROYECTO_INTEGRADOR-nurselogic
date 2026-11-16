package com.salud.proyecto_integrador.service;

import com.salud.proyecto_integrador.dao.AlertaClinicaDAO;
import com.salud.proyecto_integrador.dao.ParametrosVitalesDAO;
import com.salud.proyecto_integrador.model.AlertaClinica;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import com.salud.proyecto_integrador.model.ParametrosVitales;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio que genera alertas clínicas automáticamente
 * comparando los valores de una evaluación contra los rangos configurados.
 */
public class AlertaService {

    private final ParametrosVitalesDAO parametrosDAO = new ParametrosVitalesDAO();
    private final AlertaClinicaDAO alertaDAO = new AlertaClinicaDAO();

    public List<AlertaClinica> generarAlertas(EvaluacionClinica ev) {
        List<AlertaClinica> alertas = new ArrayList<>();

        evaluar(alertas, ev, "temperatura", ev.getTemperatura(), "Temperatura corporal");
        evaluar(alertas, ev, "presion_sistolica",
                ev.getPresionSistolica() != null ? BigDecimal.valueOf(ev.getPresionSistolica()) : null,
                "Presión sistólica");
        evaluar(alertas, ev, "presion_diastolica",
                ev.getPresionDiastolica() != null ? BigDecimal.valueOf(ev.getPresionDiastolica()) : null,
                "Presión diastólica");
        evaluar(alertas, ev, "frecuencia_cardiaca",
                ev.getFrecuenciaCardiaca() != null ? BigDecimal.valueOf(ev.getFrecuenciaCardiaca()) : null,
                "Frecuencia cardíaca");
        evaluar(alertas, ev, "frecuencia_respiratoria",
                ev.getFrecuenciaRespiratoria() != null ? BigDecimal.valueOf(ev.getFrecuenciaRespiratoria()) : null,
                "Frecuencia respiratoria");
        evaluar(alertas, ev, "saturacion_oxigeno", ev.getSaturacionOxigeno(), "Saturación de oxígeno");
        evaluar(alertas, ev, "glicemia", ev.getGlicemia(), "Glicemia");
        evaluar(alertas, ev, "imc", ev.getImc(), "Índice de Masa Corporal (IMC)");

        if (!alertas.isEmpty()) {
            alertaDAO.guardarTodas(alertas);
        }
        return alertas;
    }

    private void evaluar(List<AlertaClinica> alertas, EvaluacionClinica ev,
                         String codigo, BigDecimal valor, String nombreParam) {
        if (valor == null) return;

        ParametrosVitales param = parametrosDAO.buscarPorCodigo(codigo);
        if (param == null) return;

        String nivelAlerta = param.evaluarNivel(valor);
        if (nivelAlerta == null || "NORMAL".equals(nivelAlerta)) return;

        if ("temperatura".equals(codigo)) {
            if (param.getMinNormal() != null && valor.compareTo(param.getMinNormal()) < 0) nivelAlerta = "Hipotermia";
            else nivelAlerta = "Fiebre";
        } else if ("frecuencia_cardiaca".equals(codigo)) {
            if (param.getMinNormal() != null && valor.compareTo(param.getMinNormal()) < 0) nivelAlerta = "Bradicardia";
            else nivelAlerta = "Taquicardia";
        } else if ("saturacion_oxigeno".equals(codigo)) {
            if ("LEVE".equals(nivelAlerta)) nivelAlerta = "Hipoxia Leve";
            else nivelAlerta = "Hipoxia Severa";
        } else if ("glicemia".equals(codigo)) {
            if (param.getMinNormal() != null && valor.compareTo(param.getMinNormal()) < 0) nivelAlerta = "Hipoglucemia";
            else nivelAlerta = "Hiperglucemia";
        }

        String unidadStr = param.getUnidad() != null ? " " + param.getUnidad() : "";
        String mensaje = "Alerta " + nivelAlerta + " en " + param.getNombre() + ": " + valor + unidadStr;

        AlertaClinica alerta = new AlertaClinica();
        alerta.setIdEvaluacion(ev.getIdEvaluacion());
        alerta.setCodigoParametro(codigo);
        alerta.setValor(valor);
        alerta.setNivel(nivelAlerta);
        alerta.setMensaje(mensaje);
        alertas.add(alerta);
    }
}
