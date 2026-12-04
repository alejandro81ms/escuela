package com.alejandro.escuela.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    @Test
    void handleHandlerMethodValidationException_retornaErrores_cuandoParametroInvalido() {
        // Arrange
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        HandlerMethodValidationException excepcion = mock(HandlerMethodValidationException.class);
        String mensaje = "El ID debe ser positivo";
        when(excepcion.getAllErrors()).thenAnswer(invocacion ->
                List.of(new DefaultMessageSourceResolvable(null, null, mensaje)));
        ServletWebRequest peticion = new ServletWebRequest(new MockHttpServletRequest("GET", "/api/grupos/0"));

        // Act
        ResponseEntity<Object> respuesta = handler.handleHandlerMethodValidationException(
                excepcion, new HttpHeaders(), HttpStatus.BAD_REQUEST, peticion);

        // Assert
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(respuesta.getBody()).isInstanceOfSatisfying(ProblemDetail.class, problema -> {
            assertThat(problema.getDetail()).isEqualTo("Los datos enviados no son válidos.");
            assertThat(problema.getProperties()).containsEntry("errores", List.of(mensaje));
        });
    }
}
