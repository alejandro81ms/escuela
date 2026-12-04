package com.alejandro.escuela.services.calificaciones;

import com.alejandro.escuela.dto.calificacion.CalificacionRequest;
import com.alejandro.escuela.dto.calificacion.CalificacionResponse;
import com.alejandro.escuela.entities.Calificacion;
import com.alejandro.escuela.entities.Inscripcion;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.mappers.CalificacionMapper;
import com.alejandro.escuela.repositories.CalificacionRepository;
import com.alejandro.escuela.repositories.InscripcionRepository;
import com.alejandro.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CalificacionServiceImpl implements CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final InscripcionRepository inscripcionRepository;
    private final CalificacionMapper calificacionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CalificacionResponse> listar() {
        return calificacionRepository.findAll().stream().map(calificacionMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CalificacionResponse obtenerPorId(Long id) {
        return calificacionMapper.entidadAResponse(obtenerCalificacion(id));
    }

    @Override
    public CalificacionResponse registrar(CalificacionRequest request) {
        Inscripcion inscripcion = obtenerInscripcion(request.idInscripcion());
        if (calificacionRepository.existsByInscripcionId(request.idInscripcion())) {
            throw new ConflictoException("La inscripción ya tiene una calificación");
        }

        Calificacion calificacion = Calificacion.crear(inscripcion, request.calificacion());
        calificacionRepository.saveAndFlush(calificacion);
        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public CalificacionResponse actualizar(CalificacionRequest request, Long id) {
        Calificacion calificacion = obtenerCalificacion(id);
        Inscripcion inscripcion = obtenerInscripcion(request.idInscripcion());
        if (calificacionRepository.existsByInscripcionIdAndIdNot(request.idInscripcion(), id)) {
            throw new ConflictoException("La inscripción ya tiene una calificación");
        }

        calificacion.actualizar(inscripcion, request.calificacion());
        calificacionRepository.saveAndFlush(calificacion);
        return calificacionMapper.entidadAResponse(calificacion);
    }

    private Inscripcion obtenerInscripcion(Long id) {
        return ServiceUtils.obtenerEntidadOException(inscripcionRepository, id, Inscripcion.class);
    }

    @Override
    public void eliminar(Long id) {
        Calificacion calificacion = obtenerCalificacion(id);
        calificacionRepository.delete(calificacion);
        calificacionRepository.flush();
    }

    private Calificacion obtenerCalificacion(Long id) {
        return ServiceUtils.obtenerEntidadOException(calificacionRepository, id, Calificacion.class);
    }
}
