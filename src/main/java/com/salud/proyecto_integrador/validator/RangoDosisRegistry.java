package com.salud.proyecto_integrador.validator;

import com.salud.proyecto_integrador.model.RangoDosis;
import java.util.*;

public class RangoDosisRegistry {

    // Clave = id_medicamento. Rangos de dosis única (adulto), unidad principal según concentración.
    private static final Map<Integer, List<RangoDosis>> RANGOS = new HashMap<>();

    static {
        RANGOS.put(1,  List.of(new RangoDosis("mg", 500, 1000, null)));      // Amoxicilina 500mg
        RANGOS.put(2,  List.of(new RangoDosis("mg", 500, 1000, null)));      // Paracetamol 1g (Oral)
        RANGOS.put(3,  List.of(new RangoDosis("mg", 500, 1000, null)));      // Paracetamol IV
        RANGOS.put(4,  List.of(new RangoDosis("mg", 10, 60, null)));         // Ketorolaco
        RANGOS.put(5,  List.of(new RangoDosis("mg", 50, 150, null)));        // Diclofenaco
        RANGOS.put(6,  List.of(new RangoDosis("mg", 50, 100, null)));        // Tramadol
        RANGOS.put(7,  List.of(new RangoDosis("mg", 500, 2000, null)));      // Metamizol 1g
        RANGOS.put(8,  List.of(new RangoDosis("mg", 1000, 2000, null)));     // Metamizol 2g
        RANGOS.put(9,  List.of(new RangoDosis("mg", 500, 2000, null)));      // Ceftriaxona 1g
        RANGOS.put(10, List.of(new RangoDosis("mg", 1000, 2000, null)));     // Ceftriaxona 2g
        RANGOS.put(11, List.of(new RangoDosis("mg", 500, 2000, null)));      // Cefazolina
        RANGOS.put(12, List.of(new RangoDosis("mg", 250, 2000, null)));      // Ampicilina 500mg
        RANGOS.put(13, List.of(new RangoDosis("mg", 500, 2000, null)));      // Ampicilina 1g
        RANGOS.put(14, List.of(new RangoDosis("mg", 1500, 3000, null)));     // Ampicilina/Sulbactam 1.5g
        RANGOS.put(15, List.of(new RangoDosis("mg", 1500, 3000, null)));     // Ampicilina/Sulbactam 3g
        RANGOS.put(16, List.of(new RangoDosis("mg", 250, 1500, null)));      // Amikacina (dosis dependiente de peso)
        RANGOS.put(17, List.of(new RangoDosis("mg", 80, 240, null)));        // Gentamicina (dosis dependiente de peso)
        RANGOS.put(18, List.of(new RangoDosis("ui", 600000, 2400000, null))); // Penicilina G Benzatínica
        RANGOS.put(19, List.of(new RangoDosis("mg", 500, 2000, null)));      // Vancomicina 500mg
        RANGOS.put(20, List.of(new RangoDosis("mg", 500, 2000, null)));      // Vancomicina 1g
        RANGOS.put(21, List.of(new RangoDosis("mg", 4, 20, null)));          // Dexametasona
        RANGOS.put(22, List.of(new RangoDosis("mg", 100, 500, null)));       // Hidrocortisona 100mg
        RANGOS.put(23, List.of(new RangoDosis("mg", 100, 500, null)));       // Hidrocortisona 500mg
        RANGOS.put(24, List.of(new RangoDosis("mg", 125, 1000, null)));      // Metilprednisolona 500mg
        RANGOS.put(25, List.of(new RangoDosis("mg", 125, 1000, null)));      // Metilprednisolona 1g
        RANGOS.put(26, List.of(new RangoDosis("mg", 4, 12, null)));          // Betametasona
        RANGOS.put(27, List.of(new RangoDosis("mg", 10, 20, null)));         // Metoclopramida
        RANGOS.put(28, List.of(new RangoDosis("mg", 4, 8, null)));           // Ondansetrón 4mg
        RANGOS.put(29, List.of(new RangoDosis("mg", 4, 8, null)));           // Ondansetrón 8mg
        RANGOS.put(30, List.of(new RangoDosis("mg", 50, 100, null)));        // Dimenhidrinato
        RANGOS.put(31, List.of(new RangoDosis("mg", 10, 80, null)));         // Furosemida
        RANGOS.put(32, List.of(new RangoDosis("mg", 18, 22, null)));         // Enoxaparina 20mg
        RANGOS.put(33, List.of(new RangoDosis("mg", 36, 44, null)));         // Enoxaparina 40mg
        RANGOS.put(34, List.of(new RangoDosis("mg", 54, 66, null)));         // Enoxaparina 60mg
        RANGOS.put(35, List.of(new RangoDosis("ui", 5000, 10000, null)));    // Heparina sódica
        RANGOS.put(36, List.of(new RangoDosis("mg", 0.5, 1, null)));         // Atropina
        RANGOS.put(37, List.of(new RangoDosis("mg", 0.1, 1, null)));         // Adrenalina
        RANGOS.put(38, List.of(new RangoDosis("mg", 200, 250, null)));       // Dobutamina (vial completo, infusión)
        RANGOS.put(39, List.of(new RangoDosis("mg", 150, 200, null)));       // Dopamina (vial completo, infusión)
        RANGOS.put(40, List.of(new RangoDosis("ui", 1, 50, null)));          // Insulina regular
        RANGOS.put(41, List.of(new RangoDosis("ui", 5, 50, null)));          // Insulina NPH
        RANGOS.put(42, List.of(new RangoDosis("ui", 5, 60, null)));          // Insulina glargina
        RANGOS.put(43, List.of(new RangoDosis("ml", 400, 600, null)));       // NaCl 0.9% 500mL
        RANGOS.put(44, List.of(new RangoDosis("ml", 900, 1100, null)));      // NaCl 0.9% 1000mL
        RANGOS.put(45, List.of(new RangoDosis("ml", 400, 600, null)));       // Lactato Ringer 500mL
        RANGOS.put(46, List.of(new RangoDosis("ml", 900, 1100, null)));      // Lactato Ringer 1000mL
        RANGOS.put(47, List.of(new RangoDosis("ml", 400, 600, null)));       // Dextrosa 5% 500mL
        RANGOS.put(48, List.of(new RangoDosis("ml", 900, 1100, null)));      // Dextrosa 5% 1000mL
        RANGOS.put(49, List.of(new RangoDosis("meq", 10, 40, null)));        // Cloruro de potasio
        RANGOS.put(50, List.of(new RangoDosis("g", 1, 2, null)));            // Gluconato de calcio
        RANGOS.put(51, List.of(new RangoDosis("g", 1, 4, null)));            // Sulfato de magnesio
    }

    public static List<RangoDosis> obtenerRangos(Integer idMedicamento) {
        return RANGOS.getOrDefault(idMedicamento, Collections.emptyList());
    }

    public static boolean tieneRangoDefinido(Integer idMedicamento) {
        return RANGOS.containsKey(idMedicamento);
    }
}