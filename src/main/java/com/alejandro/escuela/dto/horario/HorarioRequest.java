package com.alejandro.escuela.dto.horario;

import com.alejandro.escuela.enums.DiaSemana;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear un horario")
public record HorarioRequest(

) {
}
