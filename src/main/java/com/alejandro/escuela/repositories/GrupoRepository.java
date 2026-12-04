package com.alejandro.escuela.repositories;

import com.alejandro.escuela.entities.Aula;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.entities.Grupo;
import com.alejandro.escuela.entities.Maestro;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Grupo> findParaActualizarById(Long id);

    boolean existsByMaestroId(Long idMaestro);

    boolean existsByAulaId(Long idAula);

    boolean existsByCursoId(Long idCurso);

    boolean existsByCursoAndMaestroAndAulaAndPeriodo(
            Curso curso,
            Maestro maestro,
            Aula aula,
            String periodo
    );

    boolean existsByCursoAndMaestroAndAulaAndPeriodoAndIdNot(
            Curso curso,
            Maestro maestro,
            Aula aula,
            String periodo,
            Long id
    );


}
