package com.alejandro.escuela.services.maestros;

import com.alejandro.escuela.dto.datos.DatosCurso;
import com.alejandro.escuela.dto.maestro.MaestroRequest;
import com.alejandro.escuela.dto.maestro.MaestroResponse;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Maestro;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.MaestroMapper;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.repositories.MaestroRepository;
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
class MaestroServiceImplTest {

    @Mock MaestroRepository maestroRepository;
    @Mock GrupoRepository grupoRepository;
    @Mock MaestroMapper maestroMapper;
    @Mock MaestroResponse respuesta;
    @InjectMocks MaestroServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayMaestros() {
        // Arrange
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroRepository.findAll()).thenReturn(List.of(maestro));
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(respuesta);

        // Act
        List<MaestroResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(maestroRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(maestroRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaMaestroConCursos_cuandoMaestroExiste() {
        // Arrange
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        maestro.getGrupos().add(Grupo.builder().curso(curso).build());
        DatosCurso asignado = new DatosCurso(curso.getNombre(), curso.getDescripcion(), curso.getCreditos());
        MaestroResponse esperado = new MaestroResponse(1L, maestro.obtenerNombreCompleto(), maestro.getEmail(),
                maestro.getTelefono(), List.of(asignado));
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(esperado);

        // Act
        MaestroResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado.cursos()).containsExactly(asignado);
    }

    @Test
    void eliminar_eliminaMaestro_cuandoSinGrupos() {
        // Arrange
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));

        // Act
        service.eliminar(1L);

        // Assert
        verify(maestroRepository).delete(maestro);
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneGrupos() {
        // Arrange
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(grupoRepository.existsByMaestroId(1L)).thenReturn(true);

        // Act
        assertThrows(EntidadRelacionadaException.class,
                () -> service.eliminar(1L));

        // Assert
        verify(maestroRepository, never()).saveAndFlush(any());
        verify(maestroRepository, never()).delete(any(Maestro.class));
    }

    @Test
    void registrar_registraMaestro_cuandoDatosValidos() {
        // Arrange
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroMapper.requestAEntidad(request)).thenReturn(maestro);
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(respuesta);

        // Act
        MaestroResponse resultado = service.registrar(request);

        // Assert
        verify(maestroRepository).saveAndFlush(maestro);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaConflictoException_cuandoEmailDuplicado() {
        // Arrange
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroRepository.existsByEmailIgnoreCase("luis@correo.com")).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaConflictoException_cuandoTelefonoDuplicado() {
        // Arrange
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroRepository.existsByTelefono("5512345678")).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_aceptaDatosPropios_cuandoConservaEmailYTelefono() {
        // Arrange
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(respuesta);

        // Act
        MaestroResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(maestroRepository).existsByEmailIgnoreCaseAndIdNot("luis@correo.com", 1L);
        verify(maestroRepository).existsByTelefonoAndIdNot("5512345678", 1L);
        verify(maestroRepository).saveAndFlush(maestro);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoEmailDeOtroMaestro() {
        // Arrange
        MaestroRequest request = new MaestroRequest("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot("luis@correo.com", 1L)).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.actualizar(request, 1L));

        // Assert
        verify(maestroRepository, never()).saveAndFlush(any());
    }
}
