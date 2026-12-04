package com.alejandro.escuela.dto.grupo;

import com.alejandro.escuela.dto.datos.DatosAula;
import com.alejandro.escuela.dto.datos.DatosCurso;
import com.alejandro.escuela.dto.datos.DatosMaestro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Datos de un grupo")
public record GrupoResponse(

        @Schema(description = "ID del grupo", example = "1")
        Long id,

        @Schema(description = "Curso del grupo", example = """
                {"nombre":"Matemáticas I","descripcion":"Fundamentos matemáticos","creditos":6}
                """)
        DatosCurso curso,

        @Schema(description = "Maestro del grupo", example = """
                {"nombre":"Laura Martínez Martínez","email":"laura@escuela.com","telefono":"5551010789"}
                """)
        DatosMaestro maestro,

        @Schema(description = "Aula del grupo", example = """
                {"nombre":"Aula 101","capacidad":30}
                """)
        DatosAula aula,

        @Schema(description = "Horarios del grupo", example = "[\"Lunes 08:00 - 10:00\"]")
        List<String> horarios,

        @Schema(description = "Periodo del grupo", example = "2026-01")
        String periodo

) {


}
