package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static com.alejandro.escuela.enums.DiaSemana.LUNES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GrupoTest {

    @Test
    void crear_retornaGrupo_cuandoDatosValidos() {
        // Arrange
        String periodo = "2026-01";

        // Act
        Grupo grupo = Grupo.crear(periodo);

        // Assert
        assertThat(grupo.getPeriodo()).isEqualTo("2026-01");
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoPeriodoNulo() {
        // Arrange
        String periodo = null;

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(periodo));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act
        grupo.actualizar("2026-02");

        // Assert
        assertThat(grupo.getPeriodo()).isEqualTo("2026-02");
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoPeriodoVacio() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar(""));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void asignar_asociaEntidades_cuandoSonValidas() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Aula aula = Aula.crear("Aula 101", 30);

        // Act
        grupo.asignar(curso, maestro, aula);

        // Assert
        assertThat(grupo.getCurso()).isSameAs(curso);
        assertThat(grupo.getMaestro()).isSameAs(maestro);
        assertThat(grupo.getAula()).isSameAs(aula);
    }

    @Test
    void asignar_lanzaDatoInvalidoException_cuandoFaltaMaestro() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> grupo.asignar(Curso.crear("Álgebra", "Curso de álgebra", 6), null, Aula.crear("Aula 101", 30)));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void agregarHorario_asociaAmbosLados_cuandoHorarioValido() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");

        // Act
        grupo.agregarHorario(horario);

        // Assert
        assertThat(grupo.getHorarios()).containsExactly(horario);
        assertThat(horario.getGrupo()).isSameAs(grupo);
    }

    @Test
    void agregarHorario_lanzaDatoInvalidoException_cuandoHorarioNulo() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> grupo.agregarHorario(null));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }
}
