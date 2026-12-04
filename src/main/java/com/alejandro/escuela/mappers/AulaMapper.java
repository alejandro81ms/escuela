package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.aula.AulaRequest;
import com.alejandro.escuela.dto.aula.AulaResponse;
import com.alejandro.escuela.dto.datos.DatosAula;
import com.alejandro.escuela.entities.Aula;
import org.springframework.stereotype.Component;

@Component
public class AulaMapper implements CommonMapper<AulaRequest, AulaResponse, Aula>{
    @Override
    public Aula requestAEntidad(AulaRequest request) {
        return Aula.crear(
                request.nombre(),
                request.capacidad()
        );
    }

    @Override
    public AulaResponse entidadAResponse(Aula entidad) {
        return entidad == null
                ? null
                : new AulaResponse(
                        entidad.getId(),
                        entidad.getNombre(),
                        entidad.getCapacidad()
        );
    }

    public DatosAula entidadAEntidadDatos(Aula entidad){
        return entidad == null
                ? null
                : new DatosAula(
                        entidad.getNombre(),
                    entidad.getCapacidad());
    }
}
