package com.alejandro.escuela.services.maestros;

import com.alejandro.escuela.dto.maestro.MaestroRequest;
import com.alejandro.escuela.dto.maestro.MaestroResponse;
import com.alejandro.escuela.entities.Maestro;
import com.alejandro.escuela.services.CrudService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tools.jackson.core.io.MergedStream;

@Repository
public interface MaestroService extends CrudService<MaestroRequest, MaestroResponse> {

}
