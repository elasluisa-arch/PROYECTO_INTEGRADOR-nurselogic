package com.salud.proyecto_integrador.validator;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DosisParser {

    private static final Pattern PATRON = Pattern.compile(
            "(\\d+(?:[\\.,]\\d+)?)\\s*(mg|g|mcg|ui|meq|ml|tableta[s]?|vial(?:es)?|ampolla[s]?|frasco[s]?)",
            Pattern.CASE_INSENSITIVE
    );

    public static DosisParseada parsear(String textoDosis) {
        if (textoDosis == null) return null;
        Matcher m = PATRON.matcher(textoDosis);
        if (!m.find()) return null;
        double valor = Double.parseDouble(m.group(1).replace(",", "."));
        String unidad = m.group(2).toLowerCase();
        return new DosisParseada(valor, unidad);
    }
}