package com.alejandro.escuela.dto.maestro;

import com.alejandro.escuela.dto.datos.DatosCurso;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Información de un maestro")
public record MaestroResponse(
        @Schema(description = "Id del maestro", example = "1")
        Long id,

        @Schema(description = "Nombre completo del maestro", example = "Alejandro Mejia Sanchez")
        String nombre,

        @Schema(description = "Email del maestro", example = "ejemplo@dominio.com")
        String email,

        @Schema(description = "Teléfono del maestro", example = "1234567890")
        String telefono,

        @Schema(description = "Datos de los cursos del maestro")
        List<DatosCurso> cursos
) {}
