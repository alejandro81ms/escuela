package com.alejandro.escuela.services.inscripciones;

import com.alejandro.escuela.dto.inscripcion.InscripcionRequest;
import com.alejandro.escuela.dto.inscripcion.InscripcionResponse;
import com.alejandro.escuela.entities.Alumno;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Inscripcion;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.InscripcionMapper;
import com.alejandro.escuela.repositories.AlumnoRepository;
import com.alejandro.escuela.repositories.CalificacionRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.repositories.InscripcionRepository;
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
class InscripcionServiceImplTest {

    @Mock InscripcionRepository inscripcionRepository;
    @Mock AlumnoRepository alumnoRepository;
    @Mock GrupoRepository grupoRepository;
    @Mock CalificacionRepository calificacionRepository;
    @Mock InscripcionMapper inscripcionMapper;
    @Mock InscripcionResponse respuesta;
    @InjectMocks InscripcionServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayInscripciones() {
        // Arrange
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findAll()).thenReturn(List.of(inscripcion));
        when(inscripcionMapper.entidadAResponse(inscripcion)).thenReturn(respuesta);

        // Act
        List<InscripcionResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(inscripcionRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(inscripcionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaInscripcion_cuandoInscripcionExiste() {
        // Arrange
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(inscripcionMapper.entidadAResponse(inscripcion)).thenReturn(respuesta);

        // Act
        InscripcionResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void eliminar_eliminaInscripcion_cuandoSinCalificacion() {
        // Arrange
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));

        // Act
        service.eliminar(1L);

        // Assert
        verify(inscripcionRepository).delete(inscripcion);
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneCalificacion() {
        // Arrange
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(1L)).thenReturn(true);

        // Act
        assertThrows(EntidadRelacionadaException.class,
                () -> service.eliminar(1L));

        // Assert
        verify(inscripcionRepository, never()).saveAndFlush(any());
        verify(inscripcionRepository, never()).delete(any(Inscripcion.class));
    }

    @Test
    void registrar_registraInscripcion_cuandoDatosValidos() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(1L, 2L);
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        Grupo destino = Grupo.crear("2026-02");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(destino));
        when(inscripcionMapper.entidadAResponse(any(Inscripcion.class))).thenReturn(respuesta);

        // Act
        InscripcionResponse resultado = service.registrar(request);

        // Assert
        verify(inscripcionRepository).saveAndFlush(argThat(x -> x.getAlumno() == alumno && x.getGrupo() == destino && x.getCalificacion() == null));
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaConflictoException_cuandoAlumnoYGrupoDuplicados() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(1L, 2L);
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        Grupo destino = Grupo.crear("2026-02");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(destino));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(1L, 2L)).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoAlumnoInexistente() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(1L, 2L);
        when(alumnoRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrar(request));

        // Assert
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_actualizaInscripcion_cuandoOtroGrupoValido() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(1L, 2L);
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        Grupo destino = Grupo.crear("2026-02");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(destino));
        when(inscripcionMapper.entidadAResponse(inscripcion)).thenReturn(respuesta);

        // Act
        InscripcionResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(inscripcionRepository).saveAndFlush(inscripcion);
        assertThat(inscripcion.getGrupo()).isSameAs(destino);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoCombinacionYaExistente() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(1L, 2L);
        Inscripcion inscripcion = inscripcionValida();
        when(inscripcionRepository.findById(1L)).thenReturn(Optional.of(inscripcion));
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        Grupo destino = Grupo.crear("2026-02");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(destino));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(1L, 2L, 1L)).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.actualizar(request, 1L));

        // Assert
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    private Inscripcion inscripcionValida() {
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        return Inscripcion.crear(alumno, Grupo.crear("2026-01"));
    }
}
