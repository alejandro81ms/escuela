package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.alumno.AlumnoRequest;
import com.alejandro.escuela.repositories.AlumnoRepository;
import com.alejandro.escuela.services.alumnos.AlumnoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AlumnoControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/alumnos";

    @Autowired AlumnoService service;
    @Autowired AlumnoRepository alumnoRepository;

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayAlumnos() throws Exception {
        // Arrange
        alumno();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(alumnoRepository).findAll();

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
        respuesta.andExpect(problema(404, "Alumno no encontrado con id: 999"));
    }

    @Test
    void actualizar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() throws Exception {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Lopez");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/999"), request);

        // Assert
        respuesta.andExpect(problema(404, "Alumno no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaAlumno_cuandoSinInscripciones() throws Exception {
        // Arrange
        alumno();

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_generaMatriculaYEmail_cuandoDatosValidos() throws Exception {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Lopez");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana.perez.lopez@alumnos.com"))
                .andExpect(jsonPath("$.matricula").value(matchesPattern(".{10}")));
    }

    @Test
    void registrar_lanzaDatoInvalidoException_cuandoNombreVacio() throws Exception {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("", "Perez", "Lopez");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(validacion("nombre: El nombre del alumno es requerido"));
    }

    @Test
    void obtenerPorId_retornaAlumnoConPromedio_cuandoAlumnoExiste() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8);

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio").value(8))
                .andExpect(jsonPath("$.calificaciones[0].curso").value("Álgebra"));
    }

    @Test
    void obtenerPorId_retornaPromedioCero_cuandoSinCalificaciones() throws Exception {
        // Arrange
        alumno();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio").value(0));
    }

    @Test
    void obtenerPorId_ignoraNulosEnPromedio_cuandoHayMateriasPendientes() throws Exception {
        // Arrange
        inscripcionEnero();
        calificacion(101, 8.5);
        grupo(102, 101, "2026-02");
        inscripcion(102, 102);

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio").value(8.5))
                .andExpect(jsonPath("$.calificaciones[*].calificacion", hasItem(nullValue())));
    }

    @Test
    void actualizar_regeneraMatriculaYEmail_cuandoCambiaNombre() throws Exception {
        // Arrange
        alumno();
        AlumnoRequest request = new AlumnoRequest("Eva", "Perez", "Lopez");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("eva.perez.lopez@alumnos.com"))
                .andExpect(jsonPath("$.matricula").value(not("A202600001")))
                .andExpect(jsonPath("$.matricula").value(matchesPattern(".{10}")));
    }

    @Test
    void actualizar_regeneraMatriculaYEmail_cuandoCambiaSoloApellidoMaterno() throws Exception {
        // Arrange
        alumno();
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Cruz");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana.perez.cruz@alumnos.com"))
                .andExpect(jsonPath("$.matricula").value(not("A202600001")))
                .andExpect(jsonPath("$.matricula").value(matchesPattern(".{10}")));
    }

    @Test
    void actualizar_conservaDatosAcademicos_cuandoNoHayCambios() throws Exception {
        // Arrange
        alumno();
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Lopez");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("A202600001"))
                .andExpect(jsonPath("$.email").value("ana@alumnos.com"));
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneInscripciones() throws Exception {
        // Arrange
        inscripcionEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(problema(409, "No se puede eliminar el alumno"));
    }
}
