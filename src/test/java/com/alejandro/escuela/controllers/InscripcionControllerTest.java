package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.inscripcion.InscripcionRequest;
import com.alejandro.escuela.repositories.InscripcionRepository;
import com.alejandro.escuela.services.inscripciones.InscripcionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InscripcionControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/inscripciones";

    @Autowired InscripcionService service;
    @Autowired InscripcionRepository inscripcionRepository;

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void registrar_retorna400_cuandoIdAlumnoNoPositivo(long id) throws Exception {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(id, 101L);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idAlumno: El ID debe ser positivo"));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void registrar_retorna400_cuandoIdGrupoNoPositivo(long id) throws Exception {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(101L, id);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idGrupo: El ID debe ser positivo"));
    }

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayInscripciones() throws Exception {
        // Arrange
        inscripcionEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(inscripcionRepository).findAll();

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
        respuesta.andExpect(problema(404, "Inscripcion no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaInscripcion_cuandoSinCalificacion() throws Exception {
        // Arrange
        inscripcionEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_retorna400_cuandoIdNulo() throws Exception {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(null, 101L);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idAlumno: El ID es requerido"));
    }

    @Test
    void registrar_registraInscripcion_cuandoDatosValidos() throws Exception {
        // Arrange
        grupoEnero();
        alumno();
        InscripcionRequest request = new InscripcionRequest(101L, 101L);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.calificacion").hasJsonPath())
                .andExpect(jsonPath("$.calificacion").value(nullValue()));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoAlumnoYGrupoDuplicados() throws Exception {
        // Arrange
        inscripcionEnero();
        InscripcionRequest request = new InscripcionRequest(101L, 101L);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "ya está inscrito"));
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoAlumnoInexistente() throws Exception {
        // Arrange
        grupoEnero();
        InscripcionRequest request = new InscripcionRequest(101L, 101L);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(404, "Alumno no encontrado con id: 101"));
    }

    @Test
    void obtenerPorId_retornaInscripcion_cuandoInscripcionExiste() throws Exception {
        // Arrange
        inscripcionEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.alumno.matricula").value("A202600001"))
                .andExpect(jsonPath("$.grupo.periodo").value("2026-01"));
    }

    @Test
    void actualizar_actualizaInscripcion_cuandoOtroGrupoValido() throws Exception {
        // Arrange
        inscripcionEnero();
        grupo(102, 101, "2026-02");
        InscripcionRequest request = new InscripcionRequest(101L, 102L);

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.periodo").value("2026-02"));
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoCombinacionYaExistente() throws Exception {
        // Arrange
        inscripcionEnero();
        grupo(102, 101, "2026-02");
        inscripcion(102, 102);
        InscripcionRequest request = new InscripcionRequest(101L, 102L);

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(problema(409, "ya está inscrito"));
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneCalificacion() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8.5);

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(problema(409, "tiene una calificación"));
    }
}
