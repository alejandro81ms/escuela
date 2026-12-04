package com.alejandro.escuela.mappers;

import com.alejandro.escuela.dto.horario.HorarioResponse;
import com.alejandro.escuela.entities.Horario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HorarioMapper {

    private final GrupoMapper grupoMapper;

    public HorarioResponse entidadAResponse(Horario horario) {
        return new HorarioResponse(horario.getId(), grupoMapper.entidadADatosGrupo(horario.getGrupo()),
                horario.obtenerHorario());
    }
}
