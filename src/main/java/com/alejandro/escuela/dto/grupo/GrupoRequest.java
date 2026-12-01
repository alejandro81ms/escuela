package com.alejandro.escuela.dto.grupo;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos para crear un curso")
public record GrupoRequest(
        @Schema(description = "Id del curso", example = "1")
        @NotNull(message = "El Id del curso es requerido")
        @Positive(message = "El Id del curso debe ser positivo")
        Long idCurso,

        @Schema(description = "Id del maestro", example = "1")
        @NotNull(message = "El Id del maestro es requerido")
        @Positive(message = "El Id del maestro debe ser positivo")
        Long idMaestro,

        @Schema(description = "Id del aula", example = "1")
        @NotNull(message = "El Id del aula es requerido")
        @Positive(message = "El Id del aula debe ser positivo")
        Long idAula,

        @Schema(description = "Periodo", example = "2026-01")
        @NotBlank(message = "El periodo es requerido")
        String periodo

) {
}
