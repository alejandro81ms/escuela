package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.datos.DatosAula;
import com.alejandro.escuela.dto.datos.DatosGrupo;
import com.alejandro.escuela.dto.datos.DatosCurso;
import com.alejandro.escuela.dto.datos.DatosMaestro;
import com.alejandro.escuela.dto.grupo.GrupoRequest;
import com.alejandro.escuela.dto.grupo.GrupoResponse;
import com.alejandro.escuela.entities.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GrupoMapper implements CommonMapper<GrupoRequest, GrupoResponse, Grupo>{

    private final CursoMapper cursoMapper;
    private final MaestroMapper maestroMapper;
    private final AulaMapper aulaMapper;


    @Override
    public Grupo requestAEntidad(GrupoRequest request) {
        return request == null
                ? null
                : Grupo.crear(
                        request.periodo()
                );
    }

    @Override
    public GrupoResponse entidadAResponse(Grupo entidad) {
        return entidad == null
                ? null
                : new GrupoResponse(
                        entidad.getId(),
                        entidadDatosCurso(entidad),
                        entidadDatosMaestro(entidad),
                        entidadDatosAula(entidad),
                        entidadAHorarios(entidad),
                        entidad.getPeriodo());
    }


    public Grupo requestAEntidad(GrupoRequest request, Curso curso, Maestro maestro, Aula aula) {

        if (request == null)
            return null;

        Grupo grupo = requestAEntidad(request);
        grupo.asignar(curso, maestro, aula);
        return grupo;
    }


    public DatosGrupo entidadADatosGrupo(Grupo grupo) {
        return new DatosGrupo(grupo.getCurso().getNombre(), grupo.getMaestro().obtenerNombreCompleto(),
                grupo.getAula().getNombre(), grupo.getPeriodo());
    }

    public DatosCurso entidadDatosCurso(Grupo entidad) {
        return entidad == null
                ? null
                : cursoMapper.entidadADatosCurso(
                        entidad.getCurso());
    }

    public DatosMaestro entidadDatosMaestro(Grupo entidad){
        return entidad == null
                ? null
                : maestroMapper.entidadADatosMaestro(
                        entidad.getMaestro());
    }

    public DatosAula entidadDatosAula(Grupo entidad){
        return entidad == null
                ? null
                : aulaMapper.entidadAEntidadDatos(
                        entidad.getAula()
        );
    }

    public List<String> entidadAHorarios(Grupo entidad){
        return entidad == null
                ? List.of()
                :entidad.getHorarios().stream()
                .map(Horario::obtenerHorario)
                .toList();
    }
}
