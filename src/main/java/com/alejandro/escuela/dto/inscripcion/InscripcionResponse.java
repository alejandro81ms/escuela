package com.alejandro.escuela.dto.inscripcion;

import com.alejandro.escuela.dto.datos.DatosAlumno;
import com.alejandro.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Datos de una inscripción")
public record InscripcionResponse(
        @Schema(description = "ID de la inscripción", example = "1")
        Long id,

        @Schema(description = "Alumno inscrito", example = "{\"nombre\":\"Juan Pérez López\",\"matricula\":\"A202500001\",\"email\":\"juan.perez@alumnos.com\",\"fechaIngreso\":\"10/01/2025\"}")
        DatosAlumno alumno,

        @Schema(description = "Grupo de la inscripción", example = "{\"curso\":\"Matemáticas I\",\"maestro\":\"Laura Martínez Martínez\",\"aula\":\"Aula 101\",\"periodo\":\"2026-01\"}")
        DatosGrupo grupo,

        @Schema(description = "Calificación del alumno, o null si está pendiente", example = "8.5")
        BigDecimal calificacion,

        @Schema(description = "Fecha de inscripción", example = "11/02/2026")
        String fechaInscripcion
) {}
