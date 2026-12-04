package com.alejandro.escuela.services.inscripciones;

import com.alejandro.escuela.dto.inscripcion.InscripcionRequest;
import com.alejandro.escuela.dto.inscripcion.InscripcionResponse;
import com.alejandro.escuela.entities.Alumno;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Inscripcion;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.mappers.InscripcionMapper;
import com.alejandro.escuela.repositories.AlumnoRepository;
import com.alejandro.escuela.repositories.CalificacionRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.repositories.InscripcionRepository;
import com.alejandro.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InscripcionServiceImpl implements InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;
    private final CalificacionRepository calificacionRepository;
    private final InscripcionMapper inscripcionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionResponse> listar() {
        return inscripcionRepository.findAll().stream().map(inscripcionMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InscripcionResponse obtenerPorId(Long id) {
        return inscripcionMapper.entidadAResponse(obtenerInscripcion(id));
    }

    @Override
    public InscripcionResponse registrar(InscripcionRequest request) {
        Alumno alumno = obtenerAlumno(request.idAlumno());
        Grupo grupo = obtenerGrupo(request.idGrupo());
        if (inscripcionRepository.existsByAlumnoIdAndGrupoId(request.idAlumno(), request.idGrupo())) {
            throw new ConflictoException("El alumno ya está inscrito en el grupo");
        }

        Inscripcion inscripcion = Inscripcion.crear(alumno, grupo);
        inscripcionRepository.saveAndFlush(inscripcion);
        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public InscripcionResponse actualizar(InscripcionRequest request, Long id) {
        Inscripcion inscripcion = obtenerInscripcion(id);
        Alumno alumno = obtenerAlumno(request.idAlumno());
        Grupo grupo = obtenerGrupo(request.idGrupo());
        if (inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(request.idAlumno(), request.idGrupo(), id)) {
            throw new ConflictoException("El alumno ya está inscrito en el grupo");
        }

        inscripcion.actualizar(alumno, grupo);
        inscripcionRepository.saveAndFlush(inscripcion);
        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    private Alumno obtenerAlumno(Long id) {
        return ServiceUtils.obtenerEntidadOException(alumnoRepository, id, Alumno.class);
    }

    private Grupo obtenerGrupo(Long id) {
        return ServiceUtils.obtenerEntidadOException(grupoRepository, id, Grupo.class);
    }

    @Override
    public void eliminar(Long id) {
        Inscripcion inscripcion = obtenerInscripcion(id);
        if (calificacionRepository.existsByInscripcionId(id)) {
            throw new EntidadRelacionadaException("No se puede eliminar la inscripción porque tiene una calificación");
        }
        inscripcionRepository.delete(inscripcion);
        inscripcionRepository.flush();
    }

    private Inscripcion obtenerInscripcion(Long id) {
        return ServiceUtils.obtenerEntidadOException(inscripcionRepository, id, Inscripcion.class);
    }
}
