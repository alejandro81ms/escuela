package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.curso.CursoRequest;

import com.alejandro.escuela.dto.curso.CursoResponse;
import com.alejandro.escuela.dto.datos.DatosCurso;
import com.alejandro.escuela.entities.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoMapper implements CommonMapper<CursoRequest, CursoResponse, Curso>{
    @Override
    public Curso requestAEntidad(CursoRequest request) {
        return Curso.crear(
                request.nombre(),
                request.descripcion(),
                request.creditos()
        );
    }

    @Override
    public CursoResponse entidadAResponse(Curso entidad) {
        return entidad == null
                ? null
                :new CursoResponse(
                        entidad.getId(),
                entidad.getNombre(),
                entidad.getDescripcion(),
                entidad.getCreditos());
    }

    public DatosCurso entidadADatosCurso(Curso entidad) {
        return entidad == null
                ? null
                : new DatosCurso(
                entidad.getNombre(),
                entidad.getDescripcion(),
                entidad.getCreditos());
    }
}
