package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InscripcionTest {

    @Test
    void crear_retornaInscripcion_cuandoDatosValidos() {
        // Arrange
        LocalDate hoy = LocalDate.now();

        // Act
        Inscripcion inscripcion = Inscripcion.crear(Alumno.crear(" Ana ", " Perez ", " Lopez "), Grupo.crear("2026-01"));

        // Assert
        assertThat(inscripcion.getFechaInscripcion()).isEqualTo(hoy);
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoAlumnoNulo() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Inscripcion.crear(null, grupo));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(Alumno.crear("Ana", "Perez", "Lopez"), Grupo.crear("2026-01"));
        Grupo nuevoGrupo = Grupo.crear("2026-02");

        // Act
        inscripcion.actualizar(Alumno.crear("Eva", "Cruz", "Luna"), nuevoGrupo);

        // Assert
        assertThat(inscripcion.getGrupo()).isSameAs(nuevoGrupo);
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoGrupoNulo() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear(Alumno.crear("Ana", "Perez", "Lopez"), Grupo.crear("2026-01"));

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> inscripcion.actualizar(inscripcion.getAlumno(), null));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }
}
