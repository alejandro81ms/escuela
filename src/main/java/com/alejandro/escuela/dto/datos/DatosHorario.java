package com.alejandro.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Horario de clase de un grupo")
public record DatosHorario(

        @Schema(description = "Datos de un curso", example = "Lunes 08:00 - 10:00, Miércoles 08:00 - 10:00")
        String horario
) {
}
