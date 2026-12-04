package com.alejandro.escuela.dto.grupo;


import com.alejandro.escuela.entities.Grupo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos para crear un grupo")
public record GrupoRequest(
        @Schema(description = "Id del curso", example = "1")
        @NotNull(message = "El curso es requerido")
        @Positive(message = "El id del curso debe ser positivo")
        Long idCurso,

        @Schema(description = "Id del maestro", example = "1")
        @NotNull(message = "El maestro es requerido")
        @Positive(message = "El id del maestro debe ser positivo")
        Long idMaestro,

        @Schema(description = "Id del aula", example = "1")
        @NotNull(message = "El aula es requerida")
        @Positive(message = "El id del aula debe ser positivo")
        Long idAula,

        @Schema(description = "Periodo académico en formato yyyy-MM",example = "2026-01")
        @NotBlank(message = "El periodo es requerido")
        @Pattern(regexp = Grupo.FORMATO_PERIODO,
                message = "El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01"
        )
        String periodo

) {
}

