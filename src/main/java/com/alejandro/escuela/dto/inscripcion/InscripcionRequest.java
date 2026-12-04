package com.alejandro.escuela.dto.inscripcion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos para registrar o actualizar una inscripción")
public record InscripcionRequest(
        @Schema(description = "ID del alumno", example = "1")
        @NotNull(message = "El ID es requerido")
        @Positive(message = "El ID debe ser positivo")
        Long idAlumno,

        @Schema(description = "ID del grupo", example = "1")
        @NotNull(message = "El ID es requerido")
        @Positive(message = "El ID debe ser positivo")
        Long idGrupo
) {}
