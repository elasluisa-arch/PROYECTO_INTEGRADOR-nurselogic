package com.salud.proyecto_integrador.validator;

import com.salud.proyecto_integrador.model.Medicamento;
import com.salud.proyecto_integrador.model.RangoDosis;
import java.util.List;

public class PrescripcionDosisValidator {

    /** Devuelve null si la dosis es válida, o un mensaje de error si no. */
    public static String validar(Medicamento med, String textoDosis, String viaAdministracion) {

        if (med == null || !RangoDosisRegistry.tieneRangoDefinido(med.getIdMedicamento())) {
            return null; // aún no configurado para este medicamento: no bloquea
        }

        DosisParseada parseada = DosisParser.parsear(textoDosis);
        if (parseada == null) {
            return "no se pudo interpretar la dosis '" + textoDosis + "' para " + med.getDescripcionCompleta();
        }

        List<RangoDosis> rangos = RangoDosisRegistry.obtenerRangos(med.getIdMedicamento());
        boolean valido = rangos.stream().anyMatch(r ->
                r.getUnidad().equalsIgnoreCase(parseada.getUnidad()) &&
                        parseada.getValor() >= r.getDosisMinima() &&
                        parseada.getValor() <= r.getDosisMaxima() &&
                        (r.getViaAdministracion() == null ||
                                (viaAdministracion != null && r.getViaAdministracion().equalsIgnoreCase(viaAdministracion)))
        );

        return valido ? null : "dosis '" + textoDosis + "' fuera de rango permitido para " + med.getDescripcionCompleta();
    }
}