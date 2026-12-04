package com.alejandro.escuela.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiConfigTest {

    @Autowired MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {"alumnos", "maestros", "aulas", "cursos", "grupos", "horarios", "inscripciones", "calificaciones"})
    void openAPI_documentaOperacionesYProblemas_cuandoRecursoExponeCrud(String recurso) throws Exception {
        // Arrange
        String coleccion = "$.paths['/api/" + recurso + "']";
        String elemento = "$.paths['/api/" + recurso + "/{id}']";
        String schemaError = ".content['application/problem+json'].schema['$ref']";

        // Act
        ResultActions respuesta = mockMvc.perform(get("/v3/api-docs"));

        // Assert
        respuesta.andExpect(status().isOk())
                .andExpect(jsonPath(coleccion + ".post.tags[0]").isNotEmpty())
                .andExpect(jsonPath(coleccion + ".post.summary").isNotEmpty())
                .andExpect(jsonPath(coleccion + ".post.responses['201']").exists())
                .andExpect(jsonPath(coleccion + ".get.responses['200']").exists())
                .andExpect(jsonPath(elemento + ".get.responses['404']" + schemaError).value("#/components/schemas/Problema"))
                .andExpect(jsonPath(elemento + ".put.responses['200']").exists())
                .andExpect(jsonPath(elemento + ".delete.responses['204']").exists())
                .andExpect(jsonPath(elemento + ".delete.responses['409']" + schemaError).value("#/components/schemas/Problema"))
                .andExpect(jsonPath(coleccion + ".post.responses['400']" + schemaError).value("#/components/schemas/Problema"))
                .andExpect(jsonPath(coleccion + ".post.responses['500']" + schemaError).value("#/components/schemas/Problema"));
    }
}
