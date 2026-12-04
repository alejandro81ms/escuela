package com.alejandro.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos institucionales del alumno")
public record DatosAlumno(
        @Schema(description = "Nombre completo del alumno", example = "Juan Pérez López")
        String nombre,

        @Schema(description = "Matrícula del alumno", example = "A202500001")
        String matricula,

        @Schema(description = "Email institucional", example = "juan.perez@alumnos.com")
        String email,

        @Schema(description = "Fecha de ingreso", example = "10/01/2025")
        String fechaIngreso
) {}
