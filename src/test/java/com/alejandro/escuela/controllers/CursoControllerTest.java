package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.curso.CursoRequest;
import com.alejandro.escuela.repositories.CursoRepository;
import com.alejandro.escuela.services.cursos.CursoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CursoControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/cursos";

    @Autowired CursoService service;
    @Autowired CursoRepository cursoRepository;

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayCursos() throws Exception {
        // Arrange
        curso(101, "Álgebra");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(cursoRepository).findAll();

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
        respuesta.andExpect(problema(404, "Curso no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaCurso_cuandoSinGrupos() throws Exception {
        // Arrange
        curso(101, "Álgebra");

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_registraCurso_cuandoDatosValidos() throws Exception {
        // Arrange
        CursoRequest request = new CursoRequest("Álgebra", "Curso de álgebra", 6);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Álgebra"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoNombreDuplicado() throws Exception {
        // Arrange
        curso(101, "Álgebra");
        CursoRequest request = new CursoRequest("Álgebra", "Curso de álgebra", 6);

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "nombre"));
    }

    @Test
    void obtenerPorId_retornaCurso_cuandoCursoExiste() throws Exception {
        // Arrange
        curso(101, "Álgebra");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Álgebra"));
    }

    @Test
    void actualizar_aceptaNombrePropio_cuandoConservaNombre() throws Exception {
        // Arrange
        curso(101, "Álgebra");
        CursoRequest request = new CursoRequest("Álgebra", "Curso de álgebra", 9);

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.creditos").value(9));
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoNombreDeOtroCurso() throws Exception {
        // Arrange
        curso(101, "Álgebra");
        curso(102, "Historia");
        CursoRequest request = new CursoRequest("Historia", "Curso de álgebra", 6);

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
