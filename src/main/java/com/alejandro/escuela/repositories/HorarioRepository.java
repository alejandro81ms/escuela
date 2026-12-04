package com.alejandro.escuela.repositories;

import com.alejandro.escuela.entities.Horario;
import com.alejandro.escuela.enums.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HorarioRepository extends JpaRepository<Horario, Long> {

    boolean existsByGrupoId(Long idGrupo);

    @Query("""
            select count(h) from Horario h
            where h.grupo.aula.id = :idAula and h.grupo.periodo = :periodo
              and h.diaSemana = :dia and h.horaInicio < :fin and h.horaFin > :inicio
              and (:idHorario is null or h.id <> :idHorario)
            """)
    long contarTraslapes(Long idAula, String periodo, DiaSemana dia, String inicio, String fin, Long idHorario);

    @Query("""
            select count(h) from Horario h
            where h.grupo.id <> :idGrupo and h.grupo.aula.id = :idAula and h.grupo.periodo = :periodo
              and exists (select propio.id from Horario propio where propio.grupo.id = :idGrupo
                          and propio.diaSemana = h.diaSemana
                          and propio.horaInicio < h.horaFin and propio.horaFin > h.horaInicio)
            """)
    long contarTraslapesAlMoverGrupo(Long idGrupo, Long idAula, String periodo);
}
