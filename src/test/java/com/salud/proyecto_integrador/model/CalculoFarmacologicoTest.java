package com.salud.proyecto_integrador.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CalculoFarmacologicoTest {

    @Test
    public void testCalcularGoteoExtremo() {
        CalculoFarmacologico calculo = new CalculoFarmacologico();
        // Prueba 1: Volumen muy pequeño, tiempo muy corto (1 ml en 0.5 horas con factor micro 60)
        calculo.setVolumenMl(new BigDecimal("1.00"));
        calculo.setHorasTotales(new BigDecimal("0.50")); // 30 min
        calculo.setFactorGoteo((byte) 60); // Microgotero
        
        calculo.calcular();
        
        // (1.00 * 60) / (0.50 * 60) = 2.00 microgotas/min
        assertEquals("2.00", calculo.getMicrogotasMinuto().toPlainString());
        // 2.00 / 3 = 0.67 gotas/min, redondeado a dos decimales
        assertEquals("0.67", calculo.getGotasMinuto().toPlainString());

        // Prueba 2: Valores fraccionarios extremos que requieran redondeo exacto HALF_UP
        calculo.setVolumenMl(new BigDecimal("333.33"));
        calculo.setHorasTotales(new BigDecimal("8.5")); // 510 minutos
        calculo.setFactorGoteo((byte) 20); // Macrogotero
        
        calculo.calcular();
        
        // (333.33 * 20) / (8.5 * 60) = 6666.6 / 510 = 13.07176... -> HALF_UP: 13.07
        assertEquals("13.07", calculo.getGotasMinuto().toPlainString());
        // 13.07 * 3 = 39.21
        assertEquals("39.21", calculo.getMicrogotasMinuto().toPlainString());
    }
}
