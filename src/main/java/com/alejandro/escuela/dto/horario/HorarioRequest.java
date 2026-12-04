package com.alejandro.escuela.dto.horario;

import com.alejandro.escuela.entities.Horario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos para crear un horario")
public record HorarioRequest(

        @Schema(description = "Id del grupo", example = "1")
        @NotNull(message = "El grupo es requerido")
        @Positive(message = "El id de grupo debe ser positivo")
        Long idGrupo,

        @Schema(description = "Día de la semana (puede estar en mayúsculas o minúsculas)",
                example = "Lunes",
                allowableValues = {
                        "Lunes",
                        "Martes",
                        "Miércoles",
                        "Jueves",
                        "Viernes",
                        "Sábado"
                }
        )
        @NotBlank(message = "El día de la semana es requerido")
        String dia,

        @Schema(description = "Hora de inicio", example = "10:00" )
        @NotBlank(message = "La hora de inicio es requerida")
        @Pattern(regexp = Horario.FORMATO_HORA, message = "La hora de inicio debe tener el formato HH:mm")
        String horaInicio,

        @Schema(description = "Hora de fin", example = "20:00")
        @NotBlank(message = "La hora de fin es requerida")
        @Pattern(regexp = Horario.FORMATO_HORA, message = "La hora de fin debe tener el formato HH:mm")
        String horaFin
) {
}

