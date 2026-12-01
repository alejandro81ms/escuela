package com.alejandro.escuela.dto.aula;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;


@Schema(description = "Datos necesarios para crear una aula")
public record AulaRequest(
        @Schema(description = "Nombre del aula", example = "Aula 101")
        @NotBlank(message = "El nombre del aula es requerido")
        @Size(min = 5, max=50, message = "El nombre debe tener entre 5 y 50 caracteres")
        String nombre,

        @Schema(description = "Capacidad del aula", example = "30")
        @NotNull(message = "La capacidad es requeridoa")
        @Positive(message = "La capacidad debe ser mayor a 0")
        Integer capacidad
) {
}
