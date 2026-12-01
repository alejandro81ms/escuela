package com.alejandro.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Datos de un maestro")
public record DatosMaestro(

        @Schema(description = "Nombre completo del maestro", example = "Alejandro Mejia Sanchez")
        String nombre,

        @Schema(description = "Email del maestro", example = "ejemplo@dominio.com")
        String email,

        @Schema(description = "Teléfono del maestro", example = "1234567890")
        String telefono

) {
}
