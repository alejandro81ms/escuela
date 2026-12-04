package com.alejandro.escuela.enums;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DiaSemanaTest {

    @Test
    void obtenerDiaSemanaPorDescripcion_retornaDia_cuandoTextoSinAcentoYConEspacios() {
        // Arrange
        String descripcion = " MIERCOLES ";

        // Act
        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(descripcion);

        // Assert
        assertThat(dia).isEqualTo(DiaSemana.MIERCOLES);
    }

    @Test
    void obtenerDiaSemanaPorDescripcion_lanzaDatoInvalidoException_cuandoDiaDesconocido() {
        // Arrange
        String descripcion = "Festivo";

        // Act
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> DiaSemana.obtenerDiaSemanaPorDescripcion(descripcion));

        // Assert
        assertThat(error.getMessage()).contains(descripcion);
    }
}
