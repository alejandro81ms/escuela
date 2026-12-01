package com.alejandro.escuela.dto.curso;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear un curso")
public record CursoRequest(

        @Schema(description = "Nombre del curso", example = "Matemáticas I")
        @NotBlank(message = "El nombre del curso requerido")
        @Size(min = 3, max = 100, message = "El nombre del curso debe tener entre 3 y 100 caracteres")
        String nombre,

        @Schema(description = "Descripción del curso", example = "Fundamentos matemáticos para nivel básico")
        @Size(min = 10, max = 200, message = "La descripción del curso debe tener entre 10 y 200 caracteres")
        String descripcion,

        @Schema(description = "Los creditos son requeridos", example = "6")
        @NotNull(message = "Los créditos son requeridos")
        @Positive(message = "Los créditos deben ser mayores a 0")
        Integer creditos
) {
}
