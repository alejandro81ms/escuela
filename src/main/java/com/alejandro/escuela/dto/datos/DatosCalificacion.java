package com.alejandro.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record DatosCalificacion(
        @Schema(description = "Nombre del curso", example = "Español")
        String curso,

        @Schema(description = "Periodo de la calificación")
        String periodo,

        @Schema(description = "Valor de la califiación")
        BigDecimal calificacion
) {
}
