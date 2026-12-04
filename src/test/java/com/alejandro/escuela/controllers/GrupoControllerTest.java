package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.grupo.GrupoRequest;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.services.grupos.GrupoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GrupoControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/grupos";

    @Autowired GrupoService service;
    @Autowired GrupoRepository grupoRepository;

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void registrar_retorna400_cuandoIdCursoNoPositivo(long id) throws Exception {
        // Arrange
        GrupoRequest request = new GrupoRequest(id, 101L, 101L, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idCurso: El id del curso debe ser positivo"));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void registrar_retorna400_cuandoIdMaestroNoPositivo(long id) throws Exception {
        // Arrange
        GrupoRequest request = new GrupoRequest(101L, id, 101L, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idMaestro: El id del maestro debe ser positivo"));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void registrar_retorna400_cuandoIdAulaNoPositivo(long id) throws Exception {
        // Arrange
        GrupoRequest request = new GrupoRequest(101L, 101L, id, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idAula: El id del aula debe ser positivo"));
    }

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayGrupos() throws Exception {
        // Arrange
        grupoEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(grupoRepository).findAll();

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
        respuesta.andExpect(problema(404, "Grupo no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaGrupo_cuandoSinInscripcionesNiHorarios() throws Exception {
        // Arrange
        grupoEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_retorna400_cuandoIdNulo() throws Exception {
        // Arrange
        GrupoRequest request = new GrupoRequest(null, 101L, 101L, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idCurso: El curso es requerido"));
    }

    @Test
    void registrar_registraGrupo_cuandoDatosValidos() throws Exception {
        // Arrange
        catalogo();
        GrupoRequest request = new GrupoRequest(101L, 101L, 101L, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.curso.nombre").value("Álgebra"))
                .andExpect(jsonPath("$.maestro.nombre").value("Luis Perez Lopez"))
                .andExpect(jsonPath("$.aula.nombre").value("Aula 101"));
    }

    @Test
    void registrar_registraGrupo_cuandoPeriodoValido() throws Exception {
        // Arrange
        catalogo();
        GrupoRequest request = new GrupoRequest(101L, 101L, 101L, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.periodo").value("2026-01"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoCombinacionDuplicada() throws Exception {
        // Arrange
        grupoEnero();
        GrupoRequest request = new GrupoRequest(101L, 101L, 101L, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "Ya existe un grupo con los mismos datos"));
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoCursoInexistente() throws Exception {
        // Arrange
        catalogo();
        GrupoRequest request = new GrupoRequest(999L, 101L, 101L, "2026-01");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(404, "Curso no encontrado con id: 999"));
    }

    @Test
    void obtenerPorId_retornaGrupoConHorarios_cuandoGrupoExiste() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.horarios[0]").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void actualizar_actualizaGrupo_cuandoDatosValidos() throws Exception {
        // Arrange
        grupoEnero();
        GrupoRequest request = new GrupoRequest(101L, 101L, 101L, "2026-02");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2026-02"));
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoCombinacionDeOtroGrupo() throws Exception {
        // Arrange
        grupoEnero();
        grupo(102, 101, "2026-02");
        GrupoRequest request = new GrupoRequest(101L, 101L, 101L, "2026-02");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(problema(409, "Ya existe un grupo con los mismos datos"));
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneInscripciones() throws Exception {
        // Arrange
        inscripcionEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(problema(409, "inscripciones asignadas"));
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneHorarios() throws Exception {
        // Arrange
        grupoEnero();
        horario(101, 101, "08:00", "10:00");

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(problema(409, "horarios asignados"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-1", "2026-13", "2026-00", "26-01", "2026/01", ""})
    void registrar_retorna400_cuandoPeriodoInvalido(String periodo) throws Exception {
        // Arrange
        GrupoRequest request = new GrupoRequest(101L, 101L, 101L, periodo);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("periodo: El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-1", "2026-13", "2026-00", "26-01", "2026/01", ""})
    void actualizar_retorna400_cuandoPeriodoInvalido(String periodo) throws Exception {
        // Arrange
        GrupoRequest request = new GrupoRequest(101L, 101L, 101L, periodo);

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(validacion("periodo: El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01"));
    }
}
