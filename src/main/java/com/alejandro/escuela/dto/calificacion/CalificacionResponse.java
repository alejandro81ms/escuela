package com.alejandro.escuela.dto.calificacion;

import com.alejandro.escuela.dto.datos.DatosInscripcion;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Datos de una calificación")
public record CalificacionResponse(
        @Schema(description = "ID de la calificación", example = "1")
        Long id,

        @Schema(description = "Inscripción calificada", example = "{\"grupo\":{\"curso\":\"Matemáticas I\",\"maestro\":\"Laura Martínez Martínez\",\"aula\":\"Aula 101\",\"periodo\":\"2026-01\"},\"alumno\":{\"nombre\":\"Juan Pérez López\",\"matricula\":\"A202500001\",\"email\":\"juan.perez@alumnos.com\",\"fechaIngreso\":\"10/01/2025\"},\"fechaInscripcion\":\"11/02/2026\"}")
        DatosInscripcion inscripcion,

        @Schema(description = "Calificación del alumno", example = "8.5")
        BigDecimal calificacion,

        @Schema(description = "Fecha de registro", example = "11/02/2026")
        String fechaRegistro
) {}
