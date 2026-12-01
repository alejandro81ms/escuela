package com.alejandro.escuela.dto.alumno;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para crear un alumno")
public record AlumnoRequest(
        @Schema(description = "Nombre del alumno", example = "Alejandro")
        @NotBlank(message = "El nombre del alumno es requerido")
        @Size(min = 3, max=50, message = "El nombre debe tener entre 3 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del alumno", example = "Mejia")
        @NotBlank(message = "El apellido paterno del alumno es requerido")
        @Size(min = 3, max=50, message = "El apellido paterno debe tener entre 3 y 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del alumno", example = "Sanchez")
        @NotBlank(message = "El apellido materno del alumno es requerido")
        @Size(min = 3, max=50, message = "El apellido materno debe tener entre 3 y 50 caracteres")
        String apellidoMaterno

) {}


