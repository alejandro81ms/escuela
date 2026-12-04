package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.calificacion.CalificacionRequest;
import com.alejandro.escuela.repositories.CalificacionRepository;
import com.alejandro.escuela.services.calificaciones.CalificacionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CalificacionControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/calificaciones";

    @Autowired CalificacionService service;
    @Autowired CalificacionRepository calificacionRepository;

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void registrar_retorna400_cuandoIdInscripcionNoPositivo(long id) throws Exception {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(id, new BigDecimal("8.5"));

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idInscripcion: El ID debe ser positivo"));
    }

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayCalificaciones() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8.5);

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(calificacionRepository).findAll();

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
        respuesta.andExpect(problema(404, "Calificacion no encontrado con id: 999"));
    }

    @Test
    void actualizar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() throws Exception {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(101L, new BigDecimal("8.5"));

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/999"), request);

        // Assert
        respuesta.andExpect(problema(404, "Calificacion no encontrado con id: 999"));
    }

    @Test
    void eliminar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() throws Exception {
        // Arrange
        String url = RUTA + "/999";

        // Act
        ResultActions respuesta = mockMvc.perform(delete(url));

        // Assert
        respuesta.andExpect(problema(404, "Calificacion no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaCalificacion_cuandoCalificacionExiste() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8.5);

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_retorna400_cuandoIdNulo() throws Exception {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(null, new BigDecimal("8.5"));

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("idInscripcion: El ID es requerido"));
    }

    @Test
    void registrar_registraCalificacion_cuandoDatosValidos() throws Exception {
        // Arrange
        inscripcionEnero();
        CalificacionRequest request = new CalificacionRequest(101L, new BigDecimal("8.5"));

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.calificacion").value(8.5))
                .andExpect(jsonPath("$.inscripcion.alumno.nombre").value("Ana Perez Lopez"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoInscripcionYaCalificada() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8.5);
        CalificacionRequest request = new CalificacionRequest(101L, new BigDecimal("8.5"));

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "ya tiene una calificación"));
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoInscripcionInexistente() throws Exception {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(101L, new BigDecimal("8.5"));

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(404, "Inscripcion no encontrado con id: 101"));
    }

    @Test
    void obtenerPorId_retornaCalificacion_cuandoCalificacionExiste() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8.5);

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(8.5));
    }

    @Test
    void actualizar_actualizaCalificacion_cuandoValorValido() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8.5);
        CalificacionRequest request = new CalificacionRequest(101L, new BigDecimal("9.5"));

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(9.5));
    }

    @Test
    void registrar_retorna400_cuandoCalificacionNula() throws Exception {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(101L, null);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("calificacion: La calificación es requerida"));
    }
}
