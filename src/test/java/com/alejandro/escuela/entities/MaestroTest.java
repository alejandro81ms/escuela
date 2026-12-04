package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaestroTest {

    @Test
    void crear_retornaMaestro_cuandoDatosValidos() {
        // Arrange
        String nombre = " Luis ";

        // Act
        Maestro maestro = Maestro.crear(nombre, " Perez ", " Lopez ", "luis@correo.com", "5512345678");

        // Assert
        assertThat(maestro.obtenerNombreCompleto()).isEqualTo("Luis Perez Lopez");
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoEmailVacio() {
        // Arrange
        String email = "";

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Maestro.crear("Luis", "Perez", "Lopez", email, "5512345678"));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");

        // Act
        maestro.actualizar("Maria", "Cruz", "Luna", "maria@correo.com", "5522222222");

        // Assert
        assertThat(maestro.getEmail()).isEqualTo("maria@correo.com");
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoTelefonoInvalido() {
        // Arrange
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> maestro.actualizar("Maria", "Cruz", "Luna", "maria@correo.com", "abcdefghij"));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }
}
