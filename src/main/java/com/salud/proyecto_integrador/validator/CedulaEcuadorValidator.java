package com.salud.proyecto_integrador.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementa la validación de cédula ecuatoriana
 * Utiliza ValidadorCedulaEcuador para la lógica
 */
public class CedulaEcuadorValidator implements ConstraintValidator<CedulaEcuador, String> {
    
    @Override
    public void initialize(CedulaEcuador annotation) {
        // Sin inicialización requerida
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Si es null, las anotaciones @NotNull lo manejaban
        if (value == null) {
            return true;
        }
        
        // Validar usando el validador de cédula
        return ValidadorCedulaEcuador.validar(value);
    }
}
