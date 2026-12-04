package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.alumno.AlumnoRequest;
import com.alejandro.escuela.dto.alumno.AlumnoResponse;
import com.alejandro.escuela.dto.datos.DatosCalificacion;
import com.alejandro.escuela.dto.datos.DatosAlumno;
import com.alejandro.escuela.entities.Alumno;
import com.alejandro.escuela.entities.Calificacion;
import com.alejandro.escuela.entities.Inscripcion;
import com.alejandro.escuela.utils.StringCustomUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Component
public class AlumnoMapper implements CommonMapper<AlumnoRequest, AlumnoResponse, Alumno>
{
    @Override
    public Alumno requestAEntidad(AlumnoRequest request) {
        return Alumno.crear(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno());
    }

    public Alumno requestAEntidad(AlumnoRequest request, String email, String matricula) {
        if (request == null) return null;
        Alumno alumno = requestAEntidad(request);
        alumno.asignarDatosAcademicos(email, matricula);
        return  alumno;
    }

    @Override
    public AlumnoResponse entidadAResponse(Alumno entidad) {
        return entidad == null
                ? null
                : new AlumnoResponse(
                        entidad.getId(),
                        entidad.obtenerNombreCompleto(),
                        entidad.getEmail(),
                        entidad.getMatricula(),
                        StringCustomUtils.localDateAString(entidad.getFechaIngreso()),
                        entidadDatosCalificacion(entidad),
                        entidad.calcularPromedio());
    }

    public DatosAlumno entidadADatosAlumno(Alumno alumno) {
        return new DatosAlumno(alumno.obtenerNombreCompleto(), alumno.getMatricula(), alumno.getEmail(),
                StringCustomUtils.localDateAString(alumno.getFechaIngreso()));
    }

    private List<DatosCalificacion> entidadDatosCalificacion(Alumno entidad){
        if (entidad == null || entidad.getInscripciones() == null || entidad.getInscripciones().isEmpty())
            return  List.of();

        return entidad.getInscripciones().stream()
                .map(inscripcion -> new DatosCalificacion(
                        inscripcion.getGrupo().getCurso().getNombre(),
                        inscripcion.getGrupo().getPeriodo(),
                        inscripcion.getCalificacion() != null
                                ? inscripcion.getCalificacion().getCalificacion()
                                : null
                )).toList();
    }


}
