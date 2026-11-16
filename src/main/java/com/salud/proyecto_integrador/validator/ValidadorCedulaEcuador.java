package com.salud.proyecto_integrador.validator;

/**
 * Validador de Cédula / RUC Ecuador
 * 
 * Implementa el algoritmo oficial de validación del SRI.
 * Valida formato y dígito verificador.
 */
public class ValidadorCedulaEcuador {
    
    private static final int[] MULTIPLICADORES = {3, 2, 7, 6, 5, 4, 3, 2};
    private static final int PROVINCIA_MIN = 1;
    private static final int PROVINCIA_MAX = 24;
    private static final int LONGITUD_CEDULA = 10;
    
    /**
     * Valida una cédula ecuatoriana
     * @param cedula Cédula a validar (10 dígitos)
     * @return true si es válida, false en caso contrario
     */
    public static boolean validar(String cedula) {
        // Null o vacío
        if (cedula == null || cedula.isEmpty()) {
            return false;
        }
        
        cedula = cedula.trim();
        
        // Debe tener exactamente 10 dígitos
        if (!cedula.matches("\\d{10}")) {
            return false;
        }
        
        // Validar provincia (primeros 2 dígitos)
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (provincia < PROVINCIA_MIN || provincia > PROVINCIA_MAX) {
            return false;
        }
        
        // Calcular y validar dígito verificador
        return validarDigitoVerificador(cedula);
    }
    
    /**
     * Valida el dígito verificador usando módulo 10 (cédula ecuatoriana).
     */
    private static boolean validarDigitoVerificador(String cedula) {
        int suma = 0;
        
        // Procesar primeros 9 dígitos
        for (int i = 0; i < 9; i++) {
            int digito = Character.getNumericValue(cedula.charAt(i));
            int multiplicador = (i % 2 == 0) ? 2 : 1;
            int producto = digito * multiplicador;
            if (producto >= 10) {
                producto -= 9;
            }
            suma += producto;
        }
        
        int digitoVerificadorEsperado = (10 - (suma % 10)) % 10;
        int digitoReal = Character.getNumericValue(cedula.charAt(9));
        return digitoVerificadorEsperado == digitoReal;
    }
    
    /**
     * Obtiene la provincia a partir de una cédula
     */
    public static String obtenerProvincia(String cedula) {
        if (!validar(cedula)) {
            return null;
        }
        
        int provinciaCode = Integer.parseInt(cedula.substring(0, 2));
        return PROVINCIAS.getOrDefault(provinciaCode, "Desconocida");
    }
    
    /**
     * Mapa de provincias de Ecuador
     */
    private static final java.util.Map<Integer, String> PROVINCIAS = 
        new java.util.HashMap<Integer, String>() {{
            put(1, "Azuay");
            put(2, "Bolívar");
            put(3, "Cañar");
            put(4, "Carchi");
            put(5, "Cotopaxi");
            put(6, "Chimborazo");
            put(7, "El Oro");
            put(8, "Esmeraldas");
            put(9, "Pichincha");
            put(10, "Imbabura");
            put(11, "Loja");
            put(12, "Los Ríos");
            put(13, "Manabí");
            put(14, "Morona Santiago");
            put(15, "Napo");
            put(16, "Pastaza");
            put(17, "Tungurahua");
            put(18, "Zamora Chinchipe");
            put(19, "Galápagos");
            put(20, "Sucumbíos");
            put(21, "Orellana");
            put(22, "Santo Domingo de los Tsáchilas");
            put(23, "Santa Elena");
            put(24, "Zona No Delimitada");
        }};
}
