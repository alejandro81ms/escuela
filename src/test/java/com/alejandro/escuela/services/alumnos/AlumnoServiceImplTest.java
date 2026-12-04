package com.alejandro.escuela.services.alumnos;

import com.alejandro.escuela.dto.alumno.AlumnoRequest;
import com.alejandro.escuela.dto.alumno.AlumnoResponse;
import com.alejandro.escuela.entities.Alumno;
import com.alejandro.escuela.entities.Calificacion;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Inscripcion;
import com.alejandro.escuela.exceptions.DatoInvalidoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.AlumnoMapper;
import com.alejandro.escuela.repositories.AlumnoRepository;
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
class AlumnoServiceImplTest {

    @Mock AlumnoRepository alumnoRepository;
    @Mock InscripcionRepository inscripcionRepository;
    @Mock AlumnoMapper alumnoMapper;
    @Mock AlumnoResponse respuesta;
    @InjectMocks AlumnoServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayAlumnos() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findAll()).thenReturn(List.of(alumno));
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(respuesta);

        // Act
        List<AlumnoResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(alumnoRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_eliminaAlumno_cuandoSinInscripciones() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));

        // Act
        service.eliminar(1L);

        // Assert
        verify(alumnoRepository).delete(alumno);
    }

    @Test
    void actualizar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.actualizar(request, 99L));

        // Assert
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneInscripciones() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(inscripcionRepository.existsByAlumnoId(1L)).thenReturn(true);

        // Act
        assertThrows(EntidadRelacionadaException.class,
                () -> service.eliminar(1L));

        // Assert
        verify(alumnoRepository, never()).saveAndFlush(any());
        verify(alumnoRepository, never()).delete(any(Alumno.class));
    }

    @Test
    void registrar_generaMatriculaYEmail_cuandoDatosValidos() {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Lopez");
        when(alumnoRepository.generarEmail("Ana", "Perez", "Lopez")).thenReturn("nuevo@alumnos.com");
        when(alumnoRepository.generarMatricula("Ana", "Perez", "Lopez")).thenReturn("A202600002");
        when(alumnoMapper.requestAEntidad(request, "nuevo@alumnos.com", "A202600002")).thenCallRealMethod();
        when(alumnoMapper.requestAEntidad(request)).thenCallRealMethod();
        when(alumnoMapper.entidadAResponse(any(Alumno.class))).thenReturn(respuesta);

        // Act
        AlumnoResponse resultado = service.registrar(request);

        // Assert
        verify(alumnoRepository).saveAndFlush(argThat(a -> "nuevo@alumnos.com".equals(a.getEmail())
                && "A202600002".equals(a.getMatricula())));
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaDatoInvalidoException_cuandoNombreVacio() {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("", "Perez", "Lopez");
        when(alumnoMapper.requestAEntidad(request, null, null)).thenCallRealMethod();
        when(alumnoMapper.requestAEntidad(request)).thenCallRealMethod();

        // Act
        assertThrows(DatoInvalidoException.class,
                () -> service.registrar(request));

        // Assert
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaAlumnoConPromedio_cuandoAlumnoExiste() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        Calificacion nota = Calificacion.builder().calificacion(new BigDecimal("8.50")).build();
        alumno.getInscripciones().add(Inscripcion.builder().grupo(grupoConCurso()).calificacion(nota).build());
        when(alumnoMapper.entidadAResponse(alumno)).thenCallRealMethod();

        // Act
        AlumnoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado.promedio()).isEqualByComparingTo("8.50");
    }

    @Test
    void obtenerPorId_retornaPromedioCero_cuandoSinCalificaciones() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        when(alumnoMapper.entidadAResponse(alumno)).thenCallRealMethod();

        // Act
        AlumnoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado.promedio()).isEqualByComparingTo("0.00");
    }

    @Test
    void obtenerPorId_ignoraNulosEnPromedio_cuandoHayMateriasPendientes() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        Calificacion nota = Calificacion.builder().calificacion(new BigDecimal("9.00")).build();
        alumno.getInscripciones().add(Inscripcion.builder().grupo(grupoConCurso()).calificacion(nota).build());
        alumno.getInscripciones().add(Inscripcion.crear(alumno, grupoConCurso()));
        when(alumnoMapper.entidadAResponse(alumno)).thenCallRealMethod();

        // Act
        AlumnoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado.promedio()).isEqualByComparingTo("9.00");
    }

    @Test
    void actualizar_regeneraMatriculaYEmail_cuandoCambiaNombre() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        alumno.asignarDatosAcademicos("anterior@alumnos.com", "A202600001");
        AlumnoRequest request = new AlumnoRequest("Eva", "Perez", "Lopez");
        when(alumnoRepository.generarEmail("Eva", "Perez", "Lopez")).thenReturn("nuevo@alumnos.com");
        when(alumnoRepository.generarMatricula("Eva", "Perez", "Lopez")).thenReturn("A202600002");
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(respuesta);

        // Act
        AlumnoResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(alumnoRepository).saveAndFlush(alumno);
        assertThat(alumno.getMatricula()).isEqualTo("A202600002");
        assertThat(alumno.getEmail()).isEqualTo("nuevo@alumnos.com");
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_regeneraMatriculaYEmail_cuandoCambiaSoloApellidoMaterno() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        alumno.asignarDatosAcademicos("anterior@alumnos.com", "A202600001");
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Cruz");
        when(alumnoRepository.generarEmail("Ana", "Perez", "Cruz")).thenReturn("nuevo@alumnos.com");
        when(alumnoRepository.generarMatricula("Ana", "Perez", "Cruz")).thenReturn("A202600002");
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(respuesta);

        // Act
        AlumnoResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(alumnoRepository).saveAndFlush(alumno);
        assertThat(alumno.getMatricula()).isEqualTo("A202600002");
        assertThat(alumno.getEmail()).isEqualTo("nuevo@alumnos.com");
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_conservaDatosAcademicos_cuandoNoHayCambios() {
        // Arrange
        Alumno alumno = Alumno.crear("Ana", "Perez", "Lopez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumno));
        AlumnoRequest request = new AlumnoRequest("Ana", "Perez", "Lopez");
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(respuesta);

        // Act
        AlumnoResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(alumnoRepository, never()).generarEmail(any(), any(), any());
        verify(alumnoRepository, never()).generarMatricula(any(), any(), any());
        verify(alumnoRepository, never()).saveAndFlush(any());
        assertThat(resultado).isSameAs(respuesta);
    }

    private Grupo grupoConCurso() {
        return Grupo.builder().periodo("2026-01").curso(Curso.crear("Álgebra", "Curso de álgebra", 6)).build();
    }
}
