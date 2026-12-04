package com.alejandro.escuela.services.horarios;

import com.alejandro.escuela.dto.horario.HorarioRequest;
import com.alejandro.escuela.dto.horario.HorarioResponse;
import com.alejandro.escuela.entities.Aula;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Horario;
import com.alejandro.escuela.entities.Maestro;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.DatoInvalidoException;
import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import com.alejandro.escuela.mappers.HorarioMapper;
import com.alejandro.escuela.repositories.AulaRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.repositories.HorarioRepository;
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
class HorarioServiceImplTest {

    @Mock HorarioRepository horarioRepository;
    @Mock GrupoRepository grupoRepository;
    @Mock AulaRepository aulaRepository;
    @Mock HorarioMapper horarioMapper;
    @Mock HorarioResponse respuesta;
    @InjectMocks HorarioServiceImpl service;

    @Test
    void listar_retornaLista_cuandoHayHorarios() {
        // Arrange
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");
        when(horarioRepository.findAll()).thenReturn(List.of(horario));
        when(horarioMapper.entidadAResponse(horario)).thenReturn(respuesta);

        // Act
        List<HorarioResponse> resultado = service.listar();

        // Assert
        assertThat(resultado).containsExactly(respuesta);
    }

    @Test
    void listar_propagaExcepcion_cuandoFallaRepositorio() {
        // Arrange
        IllegalStateException falla = new IllegalStateException("Repositorio no disponible");
        when(horarioRepository.findAll()).thenThrow(falla);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, service::listar);

        // Assert
        assertThat(error).isSameAs(falla);
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(99L));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_retornaHorario_cuandoHorarioExiste() {
        // Arrange
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(horarioMapper.entidadAResponse(horario)).thenReturn(respuesta);

        // Act
        HorarioResponse resultado = service.obtenerPorId(1L);

        // Assert
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void eliminar_eliminaHorario_cuandoHorarioExiste() {
        // Arrange
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));

        // Act
        service.eliminar(1L);

        // Assert
        verify(horarioRepository).delete(horario);
    }

    @Test
    void actualizar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.actualizar(request, 99L));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_lanzaRecursoNoEncontradoException_cuandoIdInexistente() {
        // Arrange
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.eliminar(99L));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
        verify(horarioRepository, never()).delete(any(Horario.class));
    }

    @Test
    void registrar_registraHorario_cuandoDatosValidos() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(aulaRepository.findParaActualizarById(3L)).thenReturn(Optional.of(grupo.getAula()));
        when(horarioMapper.entidadAResponse(any(Horario.class))).thenReturn(respuesta);

        // Act
        HorarioResponse resultado = service.registrar(request);

        // Assert
        verify(horarioRepository).contarTraslapes(3L, "2026-01", LUNES, "08:00", "10:00", null);
        verify(horarioRepository).saveAndFlush(argThat(h -> h.getGrupo() == grupo && "08:00".equals(h.getHoraInicio())));
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_registraHorario_cuandoSoloDifiereElPeriodo() {
        // Arrange
        Grupo anterior = grupoConAula("2026-01");
        Horario ocupado = Horario.crear(anterior, LUNES, "08:00", "10:00");
        Grupo grupo = Grupo.crear("2026-02");
        grupo.asignar(anterior.getCurso(), anterior.getMaestro(), anterior.getAula());
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(aulaRepository.findParaActualizarById(3L)).thenReturn(Optional.of(grupo.getAula()));
        java.util.Map<String, Long> ocupacion = java.util.Map.of(ocupado.getGrupo().getPeriodo(), 1L);
        when(horarioRepository.contarTraslapes(eq(3L), anyString(), eq(LUNES), eq("08:00"), eq("10:00"), isNull()))
                .thenAnswer(consulta -> ocupacion.getOrDefault(consulta.getArgument(1, String.class), 0L));
        when(horarioMapper.entidadAResponse(any(Horario.class))).thenReturn(respuesta);

        // Act
        HorarioResponse resultado = service.registrar(request);

        // Assert
        verify(horarioRepository).contarTraslapes(3L, "2026-02", LUNES, "08:00", "10:00", null);
        verify(horarioRepository).saveAndFlush(argThat(h -> h.getGrupo() == grupo && "08:00".equals(h.getHoraInicio())));
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_actualizaHorario_cuandoDatosValidos() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        Horario horario = Horario.crear(grupo, LUNES, "08:30", "09:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(aulaRepository.findParaActualizarById(3L)).thenReturn(Optional.of(grupo.getAula()));
        when(horarioMapper.entidadAResponse(any(Horario.class))).thenReturn(respuesta);

        // Act
        HorarioResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(horarioRepository).contarTraslapes(3L, "2026-01", LUNES, "08:00", "10:00", 1L);
        verify(horarioRepository).saveAndFlush(argThat(h -> h.getGrupo() == grupo && "08:00".equals(h.getHoraInicio())));
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void actualizar_actualizaHorario_cuandoSoloDifiereElPeriodo() {
        // Arrange
        Grupo anterior = grupoConAula("2026-01");
        Horario ocupado = Horario.crear(anterior, LUNES, "08:00", "10:00");
        Grupo grupo = Grupo.crear("2026-02");
        grupo.asignar(anterior.getCurso(), anterior.getMaestro(), anterior.getAula());
        Horario horario = Horario.crear(grupo, LUNES, "08:30", "09:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(aulaRepository.findParaActualizarById(3L)).thenReturn(Optional.of(grupo.getAula()));
        java.util.Map<String, Long> ocupacion = java.util.Map.of(ocupado.getGrupo().getPeriodo(), 1L);
        when(horarioRepository.contarTraslapes(eq(3L), anyString(), eq(LUNES), eq("08:00"), eq("10:00"), eq(1L)))
                .thenAnswer(consulta -> ocupacion.getOrDefault(consulta.getArgument(1, String.class), 0L));
        when(horarioMapper.entidadAResponse(any(Horario.class))).thenReturn(respuesta);

        // Act
        HorarioResponse resultado = service.actualizar(request, 1L);

        // Assert
        verify(horarioRepository).contarTraslapes(3L, "2026-02", LUNES, "08:00", "10:00", 1L);
        verify(horarioRepository).saveAndFlush(argThat(h -> h.getGrupo() == grupo && "08:00".equals(h.getHoraInicio())));
        assertThat(resultado).isSameAs(respuesta);
    }

    @Test
    void registrar_lanzaDatoInvalidoException_cuandoInicioPosteriorAlFin() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "10:00", "08:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));

        // Act
        assertThrows(DatoInvalidoException.class,
                () -> service.registrar(request));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaDatoInvalidoException_cuandoInicioIgualAlFin() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "10:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));

        // Act
        assertThrows(DatoInvalidoException.class,
                () -> service.registrar(request));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_lanzaDatoInvalidoException_cuandoInicioPosteriorAlFin() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "10:00", "08:00");
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));

        // Act
        assertThrows(DatoInvalidoException.class,
                () -> service.actualizar(request, 1L));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaConflictoException_cuandoAulaOcupadaPorOtroGrupo() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(aulaRepository.findParaActualizarById(3L)).thenReturn(Optional.of(grupo.getAula()));
        Grupo vecino = Grupo.crear(grupo.getPeriodo());
        vecino.asignar(Curso.crear("Historia", "Historia regional", 4), grupo.getMaestro(), grupo.getAula());
        Horario ocupado = Horario.crear(vecino, LUNES, "09:00", "11:00");
        simularTraslape(ocupado, request, null);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaConflictoException_cuandoTraslapeEnMismoGrupo() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(aulaRepository.findParaActualizarById(3L)).thenReturn(Optional.of(grupo.getAula()));
        Horario ocupado = Horario.crear(grupo, LUNES, "09:00", "11:00");
        simularTraslape(ocupado, request, null);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.registrar(request));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_lanzaConflictoException_cuandoAulaOcupadaPorOtroGrupo() {
        // Arrange
        Grupo grupo = grupoConAula("2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        Horario horario = Horario.crear(Grupo.crear("2026-01"), LUNES, "08:00", "10:00");
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.of(grupo));
        when(aulaRepository.findParaActualizarById(3L)).thenReturn(Optional.of(grupo.getAula()));
        Grupo vecino = Grupo.crear(grupo.getPeriodo());
        vecino.asignar(Curso.crear("Historia", "Historia regional", 4), grupo.getMaestro(), grupo.getAula());
        Horario ocupado = Horario.crear(vecino, LUNES, "09:00", "11:00");
        simularTraslape(ocupado, request, 1L);

        // Act
        assertThrows(ConflictoException.class,
                () -> service.actualizar(request, 1L));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_lanzaRecursoNoEncontradoException_cuandoGrupoInexistente() {
        // Arrange
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findParaActualizarById(1L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrar(request));

        // Assert
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    private void simularTraslape(Horario ocupado, HorarioRequest solicitud, Long idExcluido) {
        Grupo grupoOcupado = ocupado.getGrupo();
        when(horarioRepository.contarTraslapes(grupoOcupado.getAula().getId(), grupoOcupado.getPeriodo(),
                ocupado.getDiaSemana(), solicitud.horaInicio(), solicitud.horaFin(), idExcluido)).thenReturn(1L);
    }

    private Grupo grupoConAula(String periodo) {
        Aula aula = Aula.builder().id(3L).nombre("Aula 101").build();
        Grupo grupo = Grupo.crear(periodo);
        grupo.asignar(Curso.crear("Álgebra", "Curso de álgebra", 6),
                Maestro.crear("Luis", "Perez", "Lopez", "luis@correo.com", "5512345678"), aula);
        return grupo;
    }
}
