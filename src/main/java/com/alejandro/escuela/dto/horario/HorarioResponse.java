package com.alejandro.escuela.dto.horario;

import com.alejandro.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un horario")
public record HorarioResponse(
        @Schema(description = "ID del horario", example = "1")
        Long id,

        @Schema(description = "Grupo que recibe la clase", example = "{\"curso\":\"Matemáticas I\",\"maestro\":\"Laura Martínez Martínez\",\"aula\":\"Aula 101\",\"periodo\":\"2026-01\"}")
        DatosGrupo grupo,

        @Schema(description = "Día y horas de la clase", example = "Lunes 08:00 - 10:00")
        String horario
) {}
