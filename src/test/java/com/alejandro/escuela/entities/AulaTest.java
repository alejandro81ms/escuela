package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AulaTest {

    @Test
    void crear_retornaAula_cuandoDatosValidos() {
        // Arrange
        int capacidad = 30;

        // Act
        Aula aula = Aula.crear("Aula 101", capacidad);

        // Assert
        assertThat(aula.getCapacidad()).isEqualTo(30);
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoCapacidadNoPositiva() {
        // Arrange
        int capacidad = 0;

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Aula.crear("Aula 101", capacidad));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);

        // Act
        aula.actualizar("Aula 202", 42);

        // Assert
        assertThat(aula.getCapacidad()).isEqualTo(42);
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoNombreVacio() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> aula.actualizar("", 42));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }
}
