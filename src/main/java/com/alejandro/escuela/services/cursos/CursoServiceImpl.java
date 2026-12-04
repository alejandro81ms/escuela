package com.alejandro.escuela.services.cursos;

import com.alejandro.escuela.dto.curso.CursoRequest;
import com.alejandro.escuela.dto.curso.CursoResponse;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.mappers.CursoMapper;
import com.alejandro.escuela.repositories.CursoRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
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
public class CursoServiceImpl implements CursoService{

    private final CursoRepository cursoRepository;
    private final CursoMapper cursoMapper;
    private final GrupoRepository grupoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {

        log.info("Listando todos los cursos...");
        return cursoRepository.findAll().stream()
                .map(cursoMapper::entidadAResponse).toList();
    }


    @Override
    public CursoResponse obtenerPorId(Long id) {
        return cursoMapper.entidadAResponse(obtenerCurso(id));
    }
    private Curso obtenerCurso(Long id){
        return ServiceUtils.obtenerEntidadOException(cursoRepository, id, Curso.class);
    }


    @Override
    public CursoResponse registrar(CursoRequest request) {
        log.info("Registrando nuevo curso...");

        validarDatosUnicos(request);

        Curso curso = cursoMapper.requestAEntidad(request);
        cursoRepository.saveAndFlush(curso);

        log.info("Nuevo curso {} registrado", curso);
        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public CursoResponse actualizar(CursoRequest request, Long id) {
        Curso curso = obtenerCurso(id);

        log.info("Actualizando curso con id {}", id);

        validarCambiosUnicos(request, id);

        curso.actualizar(
                request.nombre(),
                request.descripcion(),
                request.creditos());
        cursoRepository.saveAndFlush(curso);
        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public void eliminar(Long id) {
        Curso curso = obtenerCurso(id);

        log.info("Eliminando curso con id {}", id);

        if (grupoRepository.existsByCursoId(id))
            throw new EntidadRelacionadaException("No se puede eliminar curso ya que tiene grupos asignados");

        cursoRepository.delete(curso);
        cursoRepository.flush();
    }


    private void validarDatosUnicos(CursoRequest request) {

        log.info("Validando nombre único...");
        if (cursoRepository.existsByNombreIgnoreCase(request.nombre().trim()))
            throw new ConflictoException("Ya existe un curso registrada con el nombre: " + request.nombre());
    }

    private void validarCambiosUnicos(CursoRequest request, Long id) {

        log.info("Validando nombre único...");
        if (cursoRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id))
            throw new ConflictoException("Ya existe un curso registrada con el nombre: " + request.nombre());
    }


}
