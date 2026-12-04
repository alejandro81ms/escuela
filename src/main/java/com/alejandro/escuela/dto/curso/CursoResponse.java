package com.alejandro.escuela.dto.curso;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un curso")
public record CursoResponse(

        @Schema(description = "Id del curso", example = "1")
        Long id,

        @Schema(description = "Nombre del curso", example = "Matemáticas I")
        String nombre,

        @Schema(description = "Descipción del curso", example = "Fundamentos matemáticos para nivel básico")
        String descripcion,

        @Schema(description = "Créditos", example = "6")
        Integer creditos
) {
}
