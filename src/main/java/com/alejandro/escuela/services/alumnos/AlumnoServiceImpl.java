package com.alejandro.escuela.services.alumnos;

import com.alejandro.escuela.dto.alumno.AlumnoRequest;
import com.alejandro.escuela.dto.alumno.AlumnoResponse;
import com.alejandro.escuela.dto.aula.AulaResponse;
import com.alejandro.escuela.entities.Alumno;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.mappers.AlumnoMapper;
import com.alejandro.escuela.repositories.AlumnoRepository;
import com.alejandro.escuela.repositories.InscripcionRepository;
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
public class AlumnoServiceImpl implements AlumnoService{

    private final AlumnoRepository alumnoRepository;

    private final AlumnoMapper alumnoMapper;

    private final InscripcionRepository inscripcionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AlumnoResponse> listar() {

        log.info("Listando todos los alumnos");

        return alumnoRepository.findAll().stream()
                .map(alumnoMapper::entidadAResponse).toList();
    }

    @Override
    public AlumnoResponse obtenerPorId(Long id) {
        return  alumnoMapper.entidadAResponse(obtenerAlumno(id));
    }

    @Override
    public AlumnoResponse registrar(AlumnoRequest request) {
        log.info("Registrando nuevo aluno...");

        Alumno alumno = alumnoMapper.requestAEntidad(
                request,
                generarEmail(request),
                generarMatricula(request)
        );

        alumnoRepository.saveAndFlush(alumno);

        log.info("Nuevo alumno {} registrado", alumno.obtenerNombreCompleto());
        return alumnoMapper.entidadAResponse(alumno);
    }

    @Override
    public AlumnoResponse actualizar(AlumnoRequest request, Long id) {

        Alumno alumno = obtenerAlumno(id);

        if (alumno.cambioEnDatos(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno()
        )) {
            log.info("Actualizando alumno con id: {}", id);

            alumno.actualizar(
                    request.nombre(),
                    request.apellidoPaterno(),
                    request.apellidoMaterno(),
                    generarEmail(request),
                    generarMatricula(request));

            alumnoRepository.saveAndFlush(alumno);

            log.info("Datos del alumno {} actualizados",
                    alumno.obtenerNombreCompleto());
        }

        return alumnoMapper.entidadAResponse(alumno);
    }

    @Override
    public void eliminar(Long id) {
        Alumno alumno = obtenerAlumno(id);
        log.info("Elimnando alumno con id: {}", id);

        if (inscripcionRepository.existsByAlumnoId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el alumno ya qu tiene inscripcones asignadas"
            );

        alumnoRepository.delete(alumno);
        alumnoRepository.flush();

        log.info("Alumno {} eliminado", alumno.obtenerNombreCompleto());
    }


    private Alumno obtenerAlumno(Long id){
        return ServiceUtils.obtenerEntidadOException(alumnoRepository, id, Alumno.class);
    }

    private String generarEmail(AlumnoRequest request){

        log.info("Generando email...");
        return alumnoRepository.generarEmail(
                request.nombre().trim(),
                request.apellidoPaterno().trim(),
                request.apellidoMaterno().trim());
    }

    private String generarMatricula(AlumnoRequest request){
        log.info("Generando matrícula...");
        return alumnoRepository.generarMatricula(
                request.nombre().trim(),
                request.apellidoPaterno().trim(),
                request.apellidoMaterno().trim());
    }
}
