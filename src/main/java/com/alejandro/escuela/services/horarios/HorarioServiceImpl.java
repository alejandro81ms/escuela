package com.alejandro.escuela.services.horarios;

import com.alejandro.escuela.dto.horario.HorarioRequest;
import com.alejandro.escuela.dto.horario.HorarioResponse;
import com.alejandro.escuela.entities.Aula;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Horario;
import com.alejandro.escuela.enums.DiaSemana;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.mappers.HorarioMapper;
import com.alejandro.escuela.repositories.AulaRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.repositories.HorarioRepository;
import com.alejandro.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HorarioServiceImpl implements HorarioService {

    private final HorarioRepository horarioRepository;
    private final GrupoRepository grupoRepository;
    private final AulaRepository aulaRepository;
    private final HorarioMapper horarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioResponse> listar() {
        return horarioRepository.findAll().stream().map(horarioMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioResponse obtenerPorId(Long id) {
        return horarioMapper.entidadAResponse(obtenerHorario(id));
    }

    @Override
    public HorarioResponse registrar(HorarioRequest request) {
        Grupo grupo = obtenerGrupoParaHorario(request.idGrupo());
        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(request.dia());
        Horario horario = Horario.crear(grupo, dia, request.horaInicio(), request.horaFin());
        validarDisponibilidad(grupo, dia, horario.getHoraInicio(), horario.getHoraFin(), null);
        horarioRepository.saveAndFlush(horario);
        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public HorarioResponse actualizar(HorarioRequest request, Long id) {
        Horario horario = obtenerHorario(id);
        Grupo grupo = obtenerGrupoParaHorario(request.idGrupo());
        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(request.dia());
        Horario.validarDatos(grupo, dia, request.horaInicio(), request.horaFin());
        validarDisponibilidad(grupo, dia, request.horaInicio().trim(), request.horaFin().trim(), id);
        horario.actualizar(grupo, dia, request.horaInicio(), request.horaFin());
        horarioRepository.saveAndFlush(horario);
        return horarioMapper.entidadAResponse(horario);
    }

    private Grupo obtenerGrupoParaHorario(Long id) {
        return ServiceUtils.obtenerEntidadOException(grupoRepository.findParaActualizarById(id), id, Grupo.class);
    }

    private void validarDisponibilidad(Grupo grupo, DiaSemana dia, String inicio, String fin, Long idHorario) {
        // Dos grupos distintos pueden intentar reservar simultáneamente la misma aula.
        Long idAula = grupo.getAula().getId();
        ServiceUtils.obtenerEntidadOException(aulaRepository.findParaActualizarById(idAula), idAula, Aula.class);
        if (horarioRepository.contarTraslapes(idAula, grupo.getPeriodo(), dia, inicio, fin, idHorario) > 0) {
            throw new ConflictoException("El aula ya tiene un horario asignado en ese día y periodo");
        }
    }

    @Override
    public void eliminar(Long id) {
        Horario horario = obtenerHorario(id);
        horarioRepository.delete(horario);
        horarioRepository.flush();
    }

    private Horario obtenerHorario(Long id) {
        return ServiceUtils.obtenerEntidadOException(horarioRepository, id, Horario.class);
    }
}
