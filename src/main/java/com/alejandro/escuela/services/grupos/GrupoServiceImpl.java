package com.alejandro.escuela.services.grupos;

import com.alejandro.escuela.dto.grupo.GrupoRequest;
import com.alejandro.escuela.dto.grupo.GrupoResponse;
import com.alejandro.escuela.entities.Aula;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Maestro;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.mappers.GrupoMapper;
import com.alejandro.escuela.repositories.*;
import com.alejandro.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class GrupoServiceImpl implements GrupoService{

    private final GrupoRepository grupoRepository;
    private final GrupoMapper grupoMapper;
    private final CursoRepository cursoRepository;
    private final MaestroRepository maestroRepository;
    private final AulaRepository aulaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final HorarioRepository horarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<GrupoResponse> listar() {

        log.info("Listando todos los grupos");

        return grupoRepository.findAll().stream()
                .map(grupoMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoResponse obtenerPorId(Long id) {

        return grupoMapper.entidadAResponse(obtenerGrupo(id));
    }

    @Override
    public GrupoResponse registrar(GrupoRequest request) {

        log.info("Registrando un nuevo grupo");

        Grupo grupo = grupoMapper.requestAEntidad(request);

        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        validarGrupoDuplicado(curso, maestro, aula,
                grupo.getPeriodo()
        );

        grupo.asignar(curso, maestro, aula);

        grupoRepository.saveAndFlush(grupo);

        log.info("Grupo con id {} registrado correctamente",
                grupo.getId());

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public GrupoResponse actualizar(GrupoRequest request, Long id) {

        log.info("Actualizando grupo con id: {}", id);

        Grupo grupo = ServiceUtils.obtenerEntidadOException(
                grupoRepository.findParaActualizarById(id), id, Grupo.class);

        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        Grupo.validarPeriodo(request.periodo());

        validarGrupoDuplicado(
                curso,
                maestro,
                aula,
                request.periodo().trim(),
                id
        );

        if (!grupo.getAula().getId().equals(aula.getId()) || !grupo.getPeriodo().equals(request.periodo())) {
            ServiceUtils.obtenerEntidadOException(
                    aulaRepository.findParaActualizarById(aula.getId()), aula.getId(), Aula.class);
            if (horarioRepository.contarTraslapesAlMoverGrupo(id, aula.getId(), request.periodo().trim()) > 0) {
                throw new ConflictoException("El aula ya está ocupada en uno de los horarios del grupo");
            }
        }

        grupo.actualizar(request.periodo());

        grupo.asignar(curso, maestro, aula);

        grupoRepository.saveAndFlush(grupo);

        log.info("Grupo con id {} actualizado correctamente", id);

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public void eliminar(Long id) {

        Grupo grupo = obtenerGrupo(id);

        log.info("Eliminando grupo con id: {}", id);

        if (inscripcionRepository.existsByGrupoId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el grupo porque tiene inscripciones asignadas"
            );

        if (horarioRepository.existsByGrupoId(id)) {
            throw new EntidadRelacionadaException("No se puede eliminar el grupo porque tiene horarios asignados");
        }

        grupoRepository.delete(grupo);
        grupoRepository.flush();

        log.info("Grupo con id {} eliminado correctamente", id);
    }


    private Grupo obtenerGrupo(Long id){
        return ServiceUtils.obtenerEntidadOException(grupoRepository, id, Grupo.class);
    }

    private void validarGrupoDuplicado(
            Curso curso,
            Maestro maestro,
            Aula aula,
            String periodo) {

        if (grupoRepository.existsByCursoAndMaestroAndAulaAndPeriodo(
                curso, maestro, aula, periodo)) {

            throw new ConflictoException(
                    "Ya existe un grupo con los mismos datos");
        }
    }

    private void validarGrupoDuplicado(
            Curso curso,
            Maestro maestro,
            Aula aula,
            String periodo,
            Long id) {

        if (grupoRepository.existsByCursoAndMaestroAndAulaAndPeriodoAndIdNot(
                curso, maestro, aula, periodo, id)) {

            throw new ConflictoException(
                    "Ya existe un grupo con los mismos datos");
        }
    }

    private Curso obtenerCurso(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                cursoRepository, id, Curso.class);
    }

    private Maestro obtenerMaestro(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                maestroRepository, id, Maestro.class);
    }

    private Aula obtenerAula(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                aulaRepository, id, Aula.class);
    }
}
