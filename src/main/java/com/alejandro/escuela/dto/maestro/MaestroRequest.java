package com.alejandro.escuela.dto.maestro;

import com.alejandro.escuela.utils.StringCustomUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar o actualizar un maestro")
public record MaestroRequest(
        @Schema(description = "Nombre del maestro o actualizar un maestro", example = "Alejandro")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del maestro", example = "Mejia")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 3, max = 50, message = "El apellido debe tener entre 3 y 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del maestro", example = "Sanchez")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 3, max = 50, message = "El apellido debe tener entre 3 y 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Email del maestro", example = "ejemplo@dominio.com")
        @NotBlank(message = "El email es requerido")
        @Size(min = 8, max = 100, message = "El email debe tener entre 8 y 100 caracteres")
        @Email(message = "El email debe tener un formato valido (example@dominio.com)")
        String email,

        @Schema(description = "Telefono del maestro", example = "2412228921")
        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "^[0-9]{10}", message = "El teléfono debe tener 10 dígitos")
        String telefono
) {}
