package com.alejandro.escuela.repositories;

import com.alejandro.escuela.entities.Aula;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface AulaRepository extends JpaRepository<Aula, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Aula> findParaActualizarById(Long id);

    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

}
