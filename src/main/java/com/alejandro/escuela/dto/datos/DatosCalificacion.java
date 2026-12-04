package com.alejandro.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Materia inscrita y su calificación")
public record DatosCalificacion(
        @Schema(description = "Nombre del curso", example = "Español")
        String curso,

        @Schema(description = "Periodo de la calificación", example = "2026-01")
        String periodo,

        @Schema(description = "Valor de la calificación", example = "8.5")
        BigDecimal calificacion
) {
}
