package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.datos.DatosCurso;
import com.alejandro.escuela.entities.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoMapper implements CommonMapper<Object, Object, Curso>{
    @Override
    public Curso requestAEntidad(Object request) {
        return null;
    }

    @Override
    public Object entidadAResponse(Curso entidad) {
        return null;
    }

    public DatosCurso entidadADatosCurso(Curso entidad){
        return entidad == null
                ? null
                : new DatosCurso(
                        entidad.getNombre(),
                        entidad.getDescripcion(),
                        entidad.getCreditos());
    }
}
