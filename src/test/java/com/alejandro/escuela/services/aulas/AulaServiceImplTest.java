package com.alejandro.escuela.services.aulas;

import com.alejandro.escuela.dto.aula.AulaRequest;
import com.alejandro.escuela.dto.aula.AulaResponse;
import com.alejandro.escuela.entities.Aula;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.AulaMapper;
import com.alejandro.escuela.repositories.AulaRepository;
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
class AulaServiceImplTest {

    @Mock AulaRepository aulaRepository;
    @Mock GrupoRepository grupoRepository;
    @Mock AulaMapper aulaMapper;
    @Mock AulaResponse respuesta;
    @InjectMocks AulaServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayAulas() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulaRepository.findAll()).thenReturn(List.of(aula));
        when(aulaMapper.entidadAResponse(aula)).thenReturn(respuesta);

        // Act
        List<AulaResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(aulaRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(aulaRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(aulaRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(aulaRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaAula_cuandoAulaExiste() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(aulaMapper.entidadAResponse(aula)).thenReturn(respuesta);

        // Act
        AulaResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void eliminar_eliminaAula_cuandoSinGrupos() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));

        // Act
        service.eliminar(1L);

        // Assert
        verify(aulaRepository).delete(aula);
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneGrupos() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByAulaId(1L)).thenReturn(true);

        // Act
        assertThrows(EntidadRelacionadaException.class,
                () -> service.eliminar(1L));

        // Assert
        verify(aulaRepository, never()).saveAndFlush(any());
        verify(aulaRepository, never()).delete(any(Aula.class));
    }

    @Test
    void registrar_registraAula_cuandoDatosValidos() {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulaMapper.requestAEntidad(request)).thenReturn(aula);
        when(aulaMapper.entidadAResponse(aula)).thenReturn(respuesta);

        // Act
        AulaResponse resultado = service.registrar(request);

        // Assert
        verify(aulaRepository).saveAndFlush(aula);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaConflictoException_cuandoNombreDuplicado() {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);
        when(aulaRepository.existsByNombreIgnoreCase("Aula 101")).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(aulaRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_aceptaNombrePropio_cuandoConservaNombre() {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(aulaMapper.entidadAResponse(aula)).thenReturn(respuesta);

        // Act
        AulaResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(aulaRepository).existsByNombreIgnoreCaseAndIdNot("Aula 101", 1L);
        verify(aulaRepository).saveAndFlush(aula);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoNombreDeOtraAula() {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);
        Aula aula = Aula.crear("Aula 101", 30);
        when(aulaRepository.findById(1L)).thenReturn(Optional.of(aula));
        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot("Aula 101", 1L)).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.actualizar(request, 1L));

        // Assert
        verify(aulaRepository, never()).saveAndFlush(any());
    }
}
