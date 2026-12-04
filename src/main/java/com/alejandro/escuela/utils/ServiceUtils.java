package com.alejandro.escuela.utils;

import com.alejandro.escuela.exceptions.RecursoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Slf4j
public class ServiceUtils {

    public static <E, ID> E obtenerEntidadOException(
            JpaRepository<E, ID> repository,
            ID id,
            Class<E> clase
    ) {

        String entidad = clase.getSimpleName();

        log.info("Buscando {} con id: {}", entidad, id);

        return obtenerEntidadOException(repository.findById(id), id, clase);
    }

    public static <E, ID> E obtenerEntidadOException(Optional<E> resultado, ID id, Class<E> clase) {
        return resultado.orElseThrow(
                () -> new RecursoNoEncontradoException(
                        clase.getSimpleName() + " no encontrado con id: " + id
                )
        );
    }
}
