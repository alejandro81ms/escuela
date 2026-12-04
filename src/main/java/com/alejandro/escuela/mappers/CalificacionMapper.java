package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.calificacion.CalificacionResponse;
import com.alejandro.escuela.entities.Calificacion;
import com.alejandro.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CalificacionMapper {

    private final InscripcionMapper inscripcionMapper;

    public CalificacionResponse entidadAResponse(Calificacion calificacion) {
        return new CalificacionResponse(calificacion.getId(),
                inscripcionMapper.entidadADatosInscripcion(calificacion.getInscripcion()),
                calificacion.getCalificacion(), StringCustomUtils.localDateAString(calificacion.getFechaRegistro()));
    }
}
