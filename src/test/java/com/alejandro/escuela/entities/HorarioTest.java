package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static com.alejandro.escuela.enums.DiaSemana.LUNES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HorarioTest {

    @Test
    void crear_retornaHorario_cuandoDatosValidos() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act
        Horario horario = Horario.crear(grupo, LUNES, "08:00", "10:00");

        // Assert
        assertThat(horario.obtenerHorario()).isEqualTo("Lunes 08:00 - 10:00");
    }

    @Test
    void crear_lanzaDatoInvalidoException_cuandoHorasIguales() {
        // Arrange
        String hora = "10:00";

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Horario.crear(Grupo.crear("2026-01"), LUNES, hora, hora));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void actualizar_actualizaCampos_cuandoDatosValidos() {
        // Arrange
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");

        // Act
        horario.actualizar(Grupo.crear("2026-02"), LUNES, "11:00", "12:00");

        // Assert
        assertThat(horario.obtenerHorario()).isEqualTo("Lunes 11:00 - 12:00");
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoInicioPosteriorAlFin() {
        // Arrange
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> horario.actualizar(Grupo.crear("2026-02"), LUNES, "13:00", "12:00"));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }

    @Test
    void asignarGrupo_asignaGrupo_cuandoGrupoValido() {
        // Arrange
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");
        Grupo nuevoGrupo = Grupo.crear("2026-02");

        // Act
        horario.asignarGrupo(nuevoGrupo);

        // Assert
        assertThat(horario.getGrupo()).isSameAs(nuevoGrupo);
    }

    @Test
    void asignarGrupo_lanzaDatoInvalidoException_cuandoGrupoNulo() {
        // Arrange
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> horario.asignarGrupo(null));

        // Assert
        assertThat(error.getMessage()).isNotBlank();
    }
}
