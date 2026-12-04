package com.alejandro.escuela.controllers;

import com.alejandro.escuela.repositories.AlumnoRepository;
import com.alejandro.escuela.repositories.AulaRepository;
import com.alejandro.escuela.repositories.CalificacionRepository;
import com.alejandro.escuela.repositories.CursoRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.repositories.HorarioRepository;
import com.alejandro.escuela.repositories.InscripcionRepository;
import com.alejandro.escuela.repositories.MaestroRepository;
import com.alejandro.escuela.services.alumnos.AlumnoService;
import com.alejandro.escuela.services.aulas.AulaService;
import com.alejandro.escuela.services.calificaciones.CalificacionService;
import com.alejandro.escuela.services.cursos.CursoService;
import com.alejandro.escuela.services.grupos.GrupoService;
import com.alejandro.escuela.services.horarios.HorarioService;
import com.alejandro.escuela.services.inscripciones.InscripcionService;
import com.alejandro.escuela.services.maestros.MaestroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@MockitoSpyBean(types = {
        AlumnoService.class, MaestroService.class, AulaService.class, CursoService.class,
        GrupoService.class, HorarioService.class, InscripcionService.class, CalificacionService.class,
        AlumnoRepository.class, MaestroRepository.class, AulaRepository.class, CursoRepository.class,
        GrupoRepository.class, HorarioRepository.class, InscripcionRepository.class, CalificacionRepository.class
})
abstract class CrudControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired JdbcTemplate jdbc;

    abstract String ruta();

    @Test
    void obtenerPorId_retorna400_cuandoIdCero() throws Exception {
        // Arrange
        String url = ruta() + "/0";

        // Act
        ResultActions respuesta = mockMvc.perform(get(url));

        // Assert
        respuesta.andExpect(problema(400, "Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]").value("El ID debe ser positivo"));
    }

    @Test
    void obtenerPorId_retorna400_cuandoIdNegativo() throws Exception {
        // Arrange
        String url = ruta() + "/-1";

        // Act
        ResultActions respuesta = mockMvc.perform(get(url));

        // Assert
        respuesta.andExpect(problema(400, "Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]").value("El ID debe ser positivo"));
    }

    @Test
    void registrar_retorna400_cuandoBodyVacio() throws Exception {
        // Arrange
        String url = ruta();

        // Act
        ResultActions respuesta = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON));

        // Assert
        respuesta.andExpect(problema(400, "Failed to read request"));
    }

    ResultActions enviar(MockHttpServletRequestBuilder peticion, Object datos) throws Exception {
        return mockMvc.perform(peticion.contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(datos)));
    }

    ResultMatcher problema(int codigo, String detalle) {
        return resultado -> {
            status().is(codigo).match(resultado);
            content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON).match(resultado);
            jsonPath("$.status").value(codigo).match(resultado);
            jsonPath("$.detail").value(containsString(detalle)).match(resultado);
            jsonPath("$.instance").value(resultado.getRequest().getRequestURI()).match(resultado);
        };
    }

    ResultMatcher validacion(String mensaje) {
        return resultado -> {
            problema(400, "Los datos enviados no son válidos.").match(resultado);
            jsonPath("$.errores", hasItem(mensaje)).match(resultado);
        };
    }

    void alumno() {
        jdbc.update("""
                insert into alumnos (id_alumno, nombre, apellido_paterno, apellido_materno, email, matricula, fecha_ingreso)
                values (101, 'Ana', 'Perez', 'Lopez', 'ana@alumnos.com', 'A202600001', current_date)
                """);
    }

    void aula(int id, String nombre) {
        jdbc.update("insert into aulas (id_aula, nombre, capacidad) values (?, ?, 30)", id, nombre);
    }

    void curso(int id, String nombre) {
        jdbc.update("insert into cursos (id_curso, nombre, descripcion, creditos) values (?, ?, 'Curso introductorio', 6)",
                id, nombre);
    }

    void maestro(int id, String email, String telefono) {
        jdbc.update("""
                insert into maestros (id_maestro, nombre, apellido_paterno, apellido_materno, email, telefono)
                values (?, 'Luis', 'Perez', 'Lopez', ?, ?)
                """, id, email, telefono);
    }

    void catalogo() {
        curso(101, "Álgebra");
        maestro(101, "luis@correo.com", "5512345678");
        aula(101, "Aula 101");
    }

    void grupo(int id, int idCurso, String periodo) {
        jdbc.update("insert into grupos (id_grupo, id_curso, id_maestro, id_aula, periodo) values (?, ?, 101, 101, ?)",
                id, idCurso, periodo);
    }

    void grupoEnero() {
        catalogo();
        grupo(101, 101, "2026-01");
    }

    void horario(int id, int idGrupo, String inicio, String fin) {
        jdbc.update("insert into horarios (id_horario, id_grupo, dia, hora_inicio, hora_fin) values (?, ?, 'LUNES', ?, ?)",
                id, idGrupo, inicio, fin);
    }

    void inscripcion(int id, int idGrupo) {
        jdbc.update("insert into inscripciones (id_inscripcion, id_alumno, id_grupo, fecha_inscripcion) values (?, 101, ?, current_date)",
                id, idGrupo);
    }

    void inscripcionEnero() {
        alumno();
        grupoEnero();
        inscripcion(101, 101);
    }

    void calificacion(int idInscripcion, double valor) {
        jdbc.update("insert into calificaciones (id_calificacion, id_inscripcion, calificacion, fecha_registro) values (101, ?, ?, current_date)",
                idInscripcion, valor);
    }
}
