package com.alejandro.escuela.services.calificaciones;

import com.alejandro.escuela.dto.calificacion.CalificacionRequest;
import com.alejandro.escuela.dto.calificacion.CalificacionResponse;
import com.alejandro.escuela.entities.Alumno;
import com.alejandro.escuela.entities.Calificacion;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Inscripcion;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.CalificacionMapper;
import com.alejandro.escuela.repositories.CalificacionRepository;
import com.alejandro.escuela.repositories.InscripcionRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalificacionServiceImplTest {

    @Mock CalificacionRepository calificacionRepository;
    @Mock InscripcionRepository inscripcionRepository;
    @Mock CalificacionMapper calificacionMapper;
    @Mock CalificacionResponse respuesta;
    @InjectMocks CalificacionServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayCalificaciones() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcionValida(), new BigDecimal("8.5"));
        when(calificacionRepository.findAll()).thenReturn(List.of(calificacion));
        when(calificacionMapper.entidadAResponse(calificacion)).thenReturn(respuesta);

        // Act
        List<CalificacionResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(calificacionRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaCalificacion_cuandoCalificacionExiste() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcionValida(), new BigDecimal("8.5"));
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(calificacion));
        when(calificacionMapper.entidadAResponse(calificacion)).thenReturn(respuesta);

        // Act
        CalificacionResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void eliminar_eliminaCalificacion_cuandoCalificacionExiste() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(inscripcionValida(), new BigDecimal("8.5"));
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(calificacion));

        // Act
        service.eliminar(1L);

        // Assert
        verify(calificacionRepository).delete(calificacion);
    }

    @Test
    void actualizar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(1L, new BigDecimal("8.5"));
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.actualizar(request, 99L));

        // Assert
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(calificacionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.eliminar(99L));

        // Assert
        verify(calificacionRepository, never()).saveAndFlush(any());
        verify(calificacionRepository, never()).delete(any(Calificacion.class));
    }

    @Test
    void registrar_registraCalificacion_cuandoDatosValidos() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(1L, new BigDecimal("8.5"));
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionMapper.entidadAResponse(any(Calificacion.class))).thenReturn(respuesta);

        // Act
        CalificacionResponse resultado = service.registrar(request);

        // Assert
        verify(calificacionRepository).saveAndFlush(argThat(x -> x.getInscripcion() == inscripcion && x.getCalificacion().compareTo(request.calificacion()) == 0));
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaConflictoException_cuandoInscripcionYaCalificada() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(1L, new BigDecimal("8.5"));
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(1L)).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoInscripcionInexistente() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(1L, new BigDecimal("8.5"));
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrar(request));

        // Assert
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_actualizaCalificacion_cuandoValorValido() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(1L, new BigDecimal("9.5"));
        Calificacion calificacion = Calificacion.crear(inscripcionValida(), new BigDecimal("8.5"));
        when(calificacionRepository.findById(1L)).thenReturn(Optional.of(calificacion));
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionMapper.entidadAResponse(calificacion)).thenReturn(respuesta);

        // Act
        CalificacionResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(calificacionRepository).saveAndFlush(calificacion);
        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("9.5");
        assertThat(resultado).isSameAs(respuesta);
    }

    private Inscripcion inscripcionValida() {
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        return Inscripcion.crear(alumno, Grupo.crear("2026-01"));
    }
}
