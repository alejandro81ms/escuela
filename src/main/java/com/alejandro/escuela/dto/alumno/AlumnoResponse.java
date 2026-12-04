package com.alejandro.escuela.dto.alumno;


import com.alejandro.escuela.dto.datos.DatosCalificacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Datos de un alumno")
public record AlumnoResponse(

        @Schema(description = "Id del alumno", example = "1")
        Long id,

        @Schema(description = "Nombre completo del alumno", example = "Alejandro Mejia Sanchez")
        String nombre,

        @Schema(description = "Correo del alumno", example = "alejandro.mejia@alumnos.com")
        String email,

        @Schema(description = "Matricula del alumno", example = "A202500110")
        String matricula,

        @Schema(description = "Fecha de ingreso", example = "10/01/2025")
        String fechaIngreso,

        @Schema(description = "Calificaciones del alumno", example = """
                [{"curso":"Matemáticas I","periodo":"2026-01","calificacion":8.5}]
                """)
        List<DatosCalificacion> calificaciones,

        @Schema(description = "Promedio del alumno", example = "8")
        BigDecimal promedio



) {

}
