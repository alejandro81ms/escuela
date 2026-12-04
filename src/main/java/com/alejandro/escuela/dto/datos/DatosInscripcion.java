package com.alejandro.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen de la inscripción")
public record DatosInscripcion(
        @Schema(description = "Alumno inscrito", example = "{\"nombre\":\"Juan Pérez López\",\"matricula\":\"A202500001\",\"email\":\"juan.perez@alumnos.com\",\"fechaIngreso\":\"10/01/2025\"}")
        DatosAlumno alumno,

        @Schema(description = "Grupo de la inscripción", example = "{\"curso\":\"Matemáticas I\",\"maestro\":\"Laura Martínez Martínez\",\"aula\":\"Aula 101\",\"periodo\":\"2026-01\"}")
        DatosGrupo grupo,

        @Schema(description = "Fecha de inscripción", example = "11/02/2026")
        String fechaInscripcion
) {}
