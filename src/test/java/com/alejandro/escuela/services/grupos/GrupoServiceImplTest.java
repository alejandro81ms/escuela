package com.alejandro.escuela.services.grupos;

import com.alejandro.escuela.dto.grupo.GrupoRequest;
import com.alejandro.escuela.dto.grupo.GrupoResponse;
import com.alejandro.escuela.entities.Aula;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Horario;
import com.alejandro.escuela.entities.Maestro;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.GrupoMapper;
import com.alejandro.escuela.repositories.AulaRepository;
import com.alejandro.escuela.repositories.CursoRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.repositories.HorarioRepository;
import com.alejandro.escuela.repositories.InscripcionRepository;
import com.alejandro.escuela.repositories.MaestroRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.alejandro.escuela.enums.DiaSemana.LUNES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GrupoServiceImplTest {

    @Mock GrupoRepository grupoRepository;
    @Mock CursoRepository cursoRepository;
    @Mock MaestroRepository maestroRepository;
    @Mock AulaRepository aulaRepository;
    @Mock InscripcionRepository inscripcionRepository;
    @Mock HorarioRepository horarioRepository;
    @Mock GrupoMapper grupoMapper;
    @Mock GrupoResponse respuesta;
    @InjectMocks GrupoServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayGrupos() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        when(grupoRepository.findAll()).thenReturn(List.of(grupo));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(respuesta);

        // Act
        List<GrupoResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(grupoRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(grupoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaGrupoConHorarios_cuandoGrupoExiste() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Horario horario = Horario.crear(grupo, LUNES, "08:00", "10:00");
        grupo.agregarHorario(horario);
        GrupoResponse esperado = new GrupoResponse(1L, null, null, null,
                List.of(horario.obtenerHorario()), grupo.getPeriodo());
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(esperado);

        // Act
        GrupoResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado.horarios()).containsExactly("Lunes 08:00 - 10:00");
    }

    @Test
    void eliminar_eliminaGrupo_cuandoSinInscripcionesNiHorarios() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // Act
        service.eliminar(1L);

        // Assert
        verify(grupoRepository).delete(grupo);
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneInscripciones() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByGrupoId(1L)).thenReturn(true);

        // Act
        assertThrows(EntidadRelacionadaException.class,
                () -> service.eliminar(1L));

        // Assert
        verify(grupoRepository, never()).saveAndFlush(any());
        verify(grupoRepository, never()).delete(any(Grupo.class));
    }

    @Test
    void eliminar_lanzaEntidadRelacionadaException_cuandoTieneHorarios() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.existsByGrupoId(1L)).thenReturn(true);

        // Act
        assertThrows(EntidadRelacionadaException.class,
                () -> service.eliminar(1L));

        // Assert
        verify(grupoRepository, never()).saveAndFlush(any());
        verify(grupoRepository, never()).delete(any(Grupo.class));
    }

    @Test
    void registrar_registraGrupo_cuandoDatosValidos() {
        // Arrange
        GrupoRequest request = new GrupoRequest(1L, 2L, 3L, "2026-01");
        Grupo grupo = Grupo.crear("2026-01");
        when(grupoMapper.requestAEntidad(request)).thenReturn(grupo);
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Aula aula = Aula.builder().id(3L).nombre("Aula 101").build();
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(2L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(respuesta);

        // Act
        GrupoResponse resultado = service.registrar(request);

        // Assert
        verify(grupoRepository).saveAndFlush(grupo);
        assertThat(grupo.getCurso()).isSameAs(curso);
        assertThat(grupo.getMaestro()).isSameAs(maestro);
        assertThat(grupo.getAula()).isSameAs(aula);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_registraGrupo_cuandoPeriodoValido() {
        // Arrange
        GrupoRequest request = new GrupoRequest(1L, 2L, 3L, "2026-01");
        Grupo grupo = Grupo.crear("2026-01");
        when(grupoMapper.requestAEntidad(request)).thenReturn(grupo);
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Aula aula = Aula.builder().id(3L).nombre("Aula 101").build();
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(2L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(respuesta);

        // Act
        GrupoResponse resultado = service.registrar(request);

        // Assert
        verify(grupoRepository).saveAndFlush(grupo);
        assertThat(grupo.getPeriodo()).isEqualTo("2026-01");
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaConflictoException_cuandoCombinacionDuplicada() {
        // Arrange
        GrupoRequest request = new GrupoRequest(1L, 2L, 3L, "2026-01");
        Grupo grupo = Grupo.crear("2026-01");
        when(grupoMapper.requestAEntidad(request)).thenReturn(grupo);
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Aula aula = Aula.builder().id(3L).nombre("Aula 101").build();
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(2L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByCursoAndMaestroAndAulaAndPeriodo(curso, maestro, aula, "2026-01")).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoCursoInexistente() {
        // Arrange
        GrupoRequest request = new GrupoRequest(1L, 2L, 3L, "2026-01");
        when(cursoRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrar(request));

        // Assert
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_actualizaGrupo_cuandoDatosValidos() {
        // Arrange
        GrupoRequest request = new GrupoRequest(1L, 2L, 3L, "2026-01");
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Aula aula = Aula.builder().id(3L).nombre("Aula 101").build();
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(2L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        grupo.asignar(curso, maestro, aula);
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(respuesta);

        // Act
        GrupoResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(grupoRepository).existsByCursoAndMaestroAndAulaAndPeriodoAndIdNot(curso, maestro, aula, "2026-01", 1L);
        verify(grupoRepository).saveAndFlush(grupo);
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoCombinacionDeOtroGrupo() {
        // Arrange
        GrupoRequest request = new GrupoRequest(1L, 2L, 3L, "2026-01");
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = Curso.crear("Álgebra", "Curso de álgebra", 6);
        Maestro maestro = Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678");
        Aula aula = Aula.builder().id(3L).nombre("Aula 101").build();
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(2L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        grupo.asignar(curso, maestro, aula);
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(grupoRepository.existsByCursoAndMaestroAndAulaAndPeriodoAndIdNot(curso, maestro, aula, "2026-01", 1L)).thenReturn(true);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.actualizar(request, 1L));

        // Assert
        verify(grupoRepository, never()).saveAndFlush(any());
    }
}
