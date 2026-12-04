package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.horario.HorarioRequest;
import com.alejandro.escuela.repositories.HorarioRepository;
import com.alejandro.escuela.services.horarios.HorarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HorarioControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/horarios";

    @Autowired HorarioService service;
    @Autowired HorarioRepository horarioRepository;

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void registrar_retorna400_cuandoIdGrupoNoPositivo(long id) throws Exception {
        // Arrange
        HorarioRequest request = new HorarioRequest(id, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idGrupo: El id de grupo debe ser positivo"));
    }

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayHorarios() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(horarioRepository).findAll();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(problema(500, "Error interno del servidor. Contacte al administrador."))
                .andExpect(jsonPath("$.detail").value("Error interno del servidor. Contacte al administrador."));
    }

    @Test
    void listar_retorna500_cuandoErrorInterno() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Detalle interno")).when(service).listar();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(problema(500, "Error interno del servidor. Contacte al administrador."))
                .andExpect(jsonPath("$.detail").value("Error interno del servidor. Contacte al administrador."));
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() throws Exception {
        // Arrange
        String url = RUTA + "/999";

        // Act
        ResultActions respuesta = mockMvc.perform(get(url));

        // Assert
        respuesta.andExpect(problema(404, "Horario no encontrado con id: 999"));
    }

    @Test
    void actualizar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() throws Exception {
        // Arrange
        HorarioRequest request = new HorarioRequest(101L, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/999"), request);

        // Assert
        respuesta.andExpect(problema(404, "Horario no encontrado con id: 999"));
    }

    @Test
    void eliminar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() throws Exception {
        // Arrange
        String url = RUTA + "/999";

        // Act
        ResultActions respuesta = mockMvc.perform(delete(url));

        // Assert
        respuesta.andExpect(problema(404, "Horario no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaHorario_cuandoHorarioExiste() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_retorna400_cuandoIdNulo() throws Exception {
        // Arrange
        HorarioRequest request = new HorarioRequest(null, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idGrupo: El grupo es requerido"));
    }

    @Test
    void registrar_registraHorario_cuandoDatosValidos() throws Exception {
        // Arrange
        grupoEnero();
        HorarioRequest request = new HorarioRequest(101L, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void registrar_registraHorario_cuandoSoloDifiereElPeriodo() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");
        grupo(102, 101, "2026-02");
        HorarioRequest request = new HorarioRequest(102L, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.grupo.periodo").value("2026-02"));
    }

    @Test
    void registrar_lanzaDatoInvalidoException_cuandoInicioPosteriorAlFin() throws Exception {
        // Arrange
        grupoEnero();
        HorarioRequest request = new HorarioRequest(101L, "Lunes", "10:00", "08:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(400, "La hora de fin debe ser mayor a la hora de inicio"));
    }

    @Test
    void registrar_lanzaDatoInvalidoException_cuandoInicioIgualAlFin() throws Exception {
        // Arrange
        grupoEnero();
        HorarioRequest request = new HorarioRequest(101L, "Lunes", "10:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(400, "La hora de fin debe ser mayor a la hora de inicio"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoAulaOcupadaPorOtroGrupo() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");
        curso(102, "Historia");
        grupo(102, 102, "2026-01");
        HorarioRequest request = new HorarioRequest(102L, "Lunes", "09:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "ya tiene un horario"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoTraslapeEnMismoGrupo() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");
        HorarioRequest request = new HorarioRequest(101L, "Lunes", "09:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "ya tiene un horario"));
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoGrupoInexistente() throws Exception {
        // Arrange
        HorarioRequest request = new HorarioRequest(999L, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(404, "Grupo no encontrado con id: 999"));
    }

    @Test
    void obtenerPorId_retornaHorario_cuandoHorarioExiste() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void actualizar_actualizaHorario_cuandoDatosValidos() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");
        HorarioRequest request = new HorarioRequest(101L, "Lunes", "08:00", "11:00");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 11:00"));
    }

    @Test
    void actualizar_actualizaHorario_cuandoSoloDifiereElPeriodo() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");
        grupo(102, 101, "2026-02");
        horario(102, 102, "11:00", "12:00");
        HorarioRequest request = new HorarioRequest(102L, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/102"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.periodo").value("2026-02"))
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoInicioPosteriorAlFin() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");
        HorarioRequest request = new HorarioRequest(101L, "Lunes", "10:00", "08:00");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(problema(400, "La hora de fin debe ser mayor a la hora de inicio"));
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoAulaOcupadaPorOtroGrupo() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");
        curso(102, "Historia");
        grupo(102, 102, "2026-01");
        horario(102, 102, "11:00", "12:00");
        HorarioRequest request = new HorarioRequest(102L, "Lunes", "08:00", "10:00");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/102"), request);

        // Assert
        respuesta.andExpect(problema(409, "ya tiene un horario"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"8:00", "25:00"})
    void registrar_retorna400_cuandoFormatoHoraInvalido(String inicio) throws Exception {
        // Arrange
        HorarioRequest request = new HorarioRequest(101L, "Lunes", inicio, "10:00");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("horaInicio: La hora de inicio debe tener el formato HH:mm"));
    }
}
