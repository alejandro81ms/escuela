package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.aula.AulaRequest;
import com.alejandro.escuela.repositories.AulaRepository;
import com.alejandro.escuela.services.aulas.AulaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AulaControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/aulas";

    @Test
    void registrar_retorna409_cuandoLaBaseRechazaUnDuplicado() throws Exception {
        // Arrange
        aula(101, "Aula 101");
        AulaRequest request = new AulaRequest("Aula 101", 30);
        doReturn(false).when(aulaRepository).existsByNombreIgnoreCase("Aula 101");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "La operación viola una restricción de datos"));
    }

    @Autowired AulaService service;
    @Autowired AulaRepository aulaRepository;

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayAulas() throws Exception {
        // Arrange
        aula(101, "Aula 101");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(aulaRepository).findAll();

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
        respuesta.andExpect(problema(404, "Aula no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaAula_cuandoSinGrupos() throws Exception {
        // Arrange
        aula(101, "Aula 101");

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_registraAula_cuandoDatosValidos() throws Exception {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Aula 101"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoNombreDuplicado() throws Exception {
        // Arrange
        aula(101, "Aula 101");
        AulaRequest request = new AulaRequest("Aula 101", 30);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "nombre"));
    }

    @Test
    void obtenerPorId_retornaAula_cuandoAulaExiste() throws Exception {
        // Arrange
        aula(101, "Aula 101");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Aula 101"));
    }

    @Test
    void actualizar_aceptaNombrePropio_cuandoConservaNombre() throws Exception {
        // Arrange
        aula(101, "Aula 101");
        AulaRequest request = new AulaRequest("Aula 101", 42);

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.capacidad").value(42));
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoNombreDeOtraAula() throws Exception {
        // Arrange
        aula(101, "Aula 101");
        aula(102, "Aula 202");
        AulaRequest request = new AulaRequest("Aula 202", 30);

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(problema(409, "nombre"));
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneGrupos() throws Exception {
        // Arrange
        grupoEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(problema(409, "grupos asignados"));
    }
}
