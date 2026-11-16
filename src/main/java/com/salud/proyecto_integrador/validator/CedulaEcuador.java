package com.salud.proyecto_integrador.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Anotación para validar cédula ecuatoriana
 * 
 * Uso:
 * @CedulaEcuador
 * private String cedula;
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CedulaEcuadorValidator.class)
@Documented
public @interface CedulaEcuador {
    String message() default "Cédula inválida (debe tener 10 dígitos y ser válida según SRI)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
