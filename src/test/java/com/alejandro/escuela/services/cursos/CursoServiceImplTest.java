package com.alejandro.escuela.services.cursos;

import com.alejandro.escuela.dto.curso.CursoRequest;
import com.alejandro.escuela.dto.curso.CursoResponse;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.CursoMapper;
import com.alejandro.escuela.repositories.CursoRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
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
class CursoServiceImplTest {

    @Mock CursoRepository cursoRepository;
    @Mock GrupoRepository grupoRepository;
    @Mock CursoMapper cursoMapper;
    @Mock CursoResponse respuesta;
    @InjectMocks CursoServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayCursos() {
        // Arrange
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        when(cursoRepository.findAll()).thenReturn(List.of(curso));
        when(cursoMapper.entidadAResponse(curso)).thenReturn(respuesta);

        // Act
        List<CursoResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(cursoRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(cursoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(cursoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(cursoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaCurso_cuandoCursoExiste() {
        // Arrange
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoMapper.entidadAResponse(curso)).thenReturn(respuesta);

        // Act
        CursoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void eliminar_eliminaCurso_cuandoSinGrupos() {
        // Arrange
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));

        // Act
        service.eliminar(1L);

        // Assert
        verify(cursoRepository).delete(curso);
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneGrupos() {
        // Arrange
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(grupoRepository.existsByCursoId(1L)).thenReturn(true);

        // Act
        assertThrows(EntidadRelacionadaException.class,
                () -> service.eliminar(1L));

        // Assert
        verify(cursoRepository, never()).saveAndFlush(any());
        verify(cursoRepository, never()).delete(any(Curso.class));
    }

    @Test
    void registrar_registraCurso_cuandoDatosValidos() {
        // Arrange
        CursoRequest request = new CursoRequest("Álgebra", "Curso de álgebra", 6);
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        when(cursoMapper.requestAEntidad(request)).thenReturn(curso);
        when(cursoMapper.entidadAResponse(curso)).thenReturn(respuesta);

        // Act
        CursoResponse resultado = service.registrar(request);

        // Assert
        verify(cursoRepository).saveAndFlush(curso);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaConflictoException_cuandoNombreDuplicado() {
        // Arrange
        CursoRequest request = new CursoRequest("Álgebra", "Curso de álgebra", 6);
        when(cursoRepository.existsByNombreIgnoreCase("Álgebra")).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(cursoRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_aceptaNombrePropio_cuandoConservaNombre() {
        // Arrange
        CursoRequest request = new CursoRequest("Álgebra", "Curso de álgebra", 6);
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoMapper.entidadAResponse(curso)).thenReturn(respuesta);

        // Act
        CursoResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(cursoRepository).existsByNombreIgnoreCaseAndIdNot("Álgebra", 1L);
        verify(cursoRepository).saveAndFlush(curso);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoNombreDeOtroCurso() {
        // Arrange
        CursoRequest request = new CursoRequest("Álgebra", "Curso de álgebra", 6);
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot("Álgebra", 1L)).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.actualizar(request, 1L));

        // Assert
        verify(cursoRepository, never()).saveAndFlush(any());
    }
}
