package com.alejandro.escuela.dto.horario;

import com.alejandro.escuela.enums.DiaSemana;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un horario")
public record HorarioResponse(
        @Schema(description = "ID del grupo", example = "1")
        Long idGrupo,

        @Schema(description = "Día de la semana", example = "Lunes")
        DiaSemana diaSemana,

        @Schema(description = "Hora de inicio", example = "08:00")
        String horaInicio,

        @Schema(description = "Hora de fin", example = "10:00")
        String horaFin
) {
}
