package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalificacionTest {

    @Test
    void crear_retornaCalificacion_cuandoDatosValidos() {
        // Arrange
        Inscripcion inscripcion = inscripcionValida();

        // Act
        Calificacion calificacion = Calificacion.crear(inscripcion, new BigDecimal("8.5"));

        // Assert
        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("8.5");
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoValorNulo() {
        // Arrange
        Inscripcion inscripcion = new Inscripcion();

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Calificacion.crear(inscripcion, null));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcionValida(), new BigDecimal("8.5"));

        // Act
        calificacion.actualizar(calificacion.getInscripcion(), new BigDecimal("9.5"));

        // Assert
        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("9.5");
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoValorNulo() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcionValida(), new BigDecimal("8.5"));

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> calificacion.actualizar(calificacion.getInscripcion(), null));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }


    private Inscripcion inscripcionValida() {
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        return Inscripcion.crear(alumno, Grupo.crear("2026-01"));
    }
}
