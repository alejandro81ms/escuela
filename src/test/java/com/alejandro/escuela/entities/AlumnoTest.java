package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlumnoTest {

    @Test
    void crear_retornaAlumno_cuandoDatosValidos() {
        // Arrange
        LocalDate hoy = LocalDate.now();

        // Act
        Alumno alumno = Alumno.crear(" Ana ", " Perez ", " Lopez ");

        // Assert
        assertThat(alumno.obtenerNombreCompleto()).isEqualTo("Ana Perez Lopez");
        assertThat(alumno.getFechaIngreso()).isEqualTo(hoy);
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoNombreVacio() {
        // Arrange
        String nombre = " ";

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Alumno.crear(nombre, "Perez", "Lopez"));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        alumno.actualizar("Eva", "Cruz", "Luna", "eva@correo.com", "A202600002");

        // Assert
        assertThat(alumno.obtenerNombreCompleto()).isEqualTo("Eva Cruz Luna");
        assertThat(alumno.getEmail()).isEqualTo("eva@correo.com");
        assertThat(alumno.getMatricula()).isEqualTo("A202600002");
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoEmailVacio() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> alumno.actualizar("Eva", "Cruz", "Luna", "", "A202600002"));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void cambioEnDatos_retornaTrue_cuandoCambiaNombre() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        boolean cambio = alumno.cambioEnDatos("Eva", "Perez", "Lopez");

        // Assert
        assertThat(cambio).isTrue();
    }

    @Test
    void cambioEnDatos_retornaFalse_cuandoMismosDatos() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        boolean cambio = alumno.cambioEnDatos("Ana", "Perez", "Lopez");

        // Assert
        assertThat(cambio).isFalse();
    }

    @Test
    void cambioEnDatos_lanzaDatoInvalidoException_cuandoApellidoPaternoVacio() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> alumno.cambioEnDatos("Ana", "", "Lopez"));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void asignarDatosAcademicos_normalizaDatos_cuandoSonValidos() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        alumno.asignarDatosAcademicos(" ANA@ALUMNOS.COM ", " A202600001 ");

        // Assert
        assertThat(alumno.getEmail()).isEqualTo("ana@alumnos.com");
        assertThat(alumno.getMatricula()).isEqualTo("A202600001");
    }

    @Test
    void asignarDatosAcademicos_lanzaDatoInvalidoException_cuandoMatriculaNoTieneDiezCaracteres() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> alumno.asignarDatosAcademicos("ana@alumnos.com", "123"));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void calcularPromedio_ignoraNulos_cuandoHayMateriasPendientes() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        alumno.getInscripciones().add(conCalificacion("8"));
        alumno.getInscripciones().add(new Inscripcion());

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertThat(promedio).isEqualByComparingTo("8.00");
    }

    @Test
    void calcularPromedio_redondeaHalfUp_cuandoHayTercerDecimal() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        alumno.getInscripciones().add(conCalificacion("8.33"));
        alumno.getInscripciones().add(conCalificacion("8.34"));

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertThat(promedio).isEqualByComparingTo("8.34");
    }

    @Test
    void calcularPromedio_retornaCero_cuandoNoHayCalificaciones() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertThat(promedio).isEqualByComparingTo("0.00");
    }

    private Inscripcion conCalificacion(String valor) {
        Calificacion nota = Calificacion.builder().calificacion(new BigDecimal(valor)).build();
        return Inscripcion.builder().calificacion(nota).build();
    }
}
