package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.maestro.MaestroRequest;
import com.alejandro.escuela.repositories.MaestroRepository;
import com.alejandro.escuela.services.maestros.MaestroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MaestroControllerTest extends CrudControllerTest {

    private static final String RUTA = "/api/maestros";

    @Autowired MaestroService service;
    @Autowired MaestroRepository maestroRepository;

    @Override
    String ruta() {
        return RUTA;
    }

    @Test
    void listar_retornaLista_cuandoHayMaestros() throws Exception {
        // Arrange
        maestro(101, "luis@correo.com", "5512345678");

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Fallo de lectura")).when(maestroRepository).findAll();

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
        respuesta.andExpect(problema(404, "Maestro no encontrado con id: 999"));
    }

    @Test
    void eliminar_eliminaMaestro_cuandoSinGrupos() throws Exception {
        // Arrange
        maestro(101, "luis@correo.com", "5512345678");

        // Act
        ResultActions respuesta = mockMvc.perform(delete(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void registrar_registraMaestro_cuandoDatosValidos() throws Exception {
        // Arrange
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Luis Perez Lopez"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoEmailDuplicado() throws Exception {
        // Arrange
        maestro(101, "luis@correo.com", "5512345678");
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "luis@correo.com", "5523456789");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "email"));
    }

    @Test
    void registrar_lanzaConflictoException_cuandoTelefonoDuplicado() throws Exception {
        // Arrange
        maestro(101, "luis@correo.com", "5512345678");
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "otro@correo.com", "5512345678");

        // Act
        ResultActions respuesta = enviar(post(RUTA), request);

        // Assert
        respuesta.andExpect(problema(409, "teléfono"));
    }

    @Test
    void obtenerPorId_retornaMaestroConCursos_cuandoMaestroExiste() throws Exception {
        // Arrange
        grupoEnero();

        // Act
        ResultActions respuesta = mockMvc.perform(get(RUTA + "/101"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.cursos[0].nombre").value("Álgebra"));
    }

    @Test
    void actualizar_aceptaDatosPropios_cuandoConservaEmailYTelefono() throws Exception {
        // Arrange
        maestro(101, "luis@correo.com", "5512345678");
        MaestroRequest request = new MaestroRequest("Carlos", "Perez", "Lopez", "luis@correo.com", "5512345678");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("luis@correo.com"));
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoEmailDeOtroMaestro() throws Exception {
        // Arrange
        maestro(101, "luis@correo.com", "5512345678");
        maestro(102, "otro@correo.com", "5523456789");
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "otro@correo.com", "5512345678");

        // Act
        ResultActions respuesta = enviar(put(RUTA + "/101"), request);

        // Assert
        respuesta.andExpect(problema(409, "email"));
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
