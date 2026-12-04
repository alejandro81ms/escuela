package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.datos.DatosInscripcion;
import com.alejandro.escuela.dto.inscripcion.InscripcionResponse;
import com.alejandro.escuela.entities.Inscripcion;
import com.alejandro.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InscripcionMapper {

    private final AlumnoMapper alumnoMapper;
    private final GrupoMapper grupoMapper;

    public DatosInscripcion entidadADatosInscripcion(Inscripcion inscripcion) {
        return new DatosInscripcion(alumnoMapper.entidadADatosAlumno(inscripcion.getAlumno()),
                grupoMapper.entidadADatosGrupo(inscripcion.getGrupo()),
                StringCustomUtils.localDateAString(inscripcion.getFechaInscripcion()));
    }

    public InscripcionResponse entidadAResponse(Inscripcion inscripcion) {
        DatosInscripcion datos = entidadADatosInscripcion(inscripcion);
        return new InscripcionResponse(inscripcion.getId(), datos.alumno(), datos.grupo(),
                inscripcion.getCalificacion() == null ? null : inscripcion.getCalificacion().getCalificacion(),
                datos.fechaInscripcion());
    }
}
