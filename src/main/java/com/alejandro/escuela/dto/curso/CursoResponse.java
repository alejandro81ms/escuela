package com.alejandro.escuela.dto.curso;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un curso")
public record CursoResponse(

        @Schema(description = "Id del curso", example = "Matemáticas I")
        Long id,

        @Schema(description = "Nombre del curso", example = "Fundamentos matemáticas para nivel básico")
        String nombre,

        @Schema(description = "Descipción del curso")
        String descripcion,

        @Schema(description = "Créditos")
        Integer creditos
) {
}
