package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CursoTest {

    @Test
    void crear_retornaCurso_cuandoDatosValidos() {
        // Arrange
        int creditos = 6;

        // Act
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", creditos);

        // Assert
        assertThat(curso.getCreditos()).isEqualTo(6);
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoCreditosNoPositivos() {
        // Arrange
        int creditos = 0;

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Curso.crear("Álgebra", "Curso de álgebra", creditos));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);

        // Act
        curso.actualizar("Historia", "Historia regional", 9);

        // Assert
        assertThat(curso.getCreditos()).isEqualTo(9);
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoNombreVacio() {
        // Arrange
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> curso.actualizar("", "Historia regional", 9));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }
}
