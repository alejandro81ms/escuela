package com.alejandro.escuela.services.aulas;

import com.alejandro.escuela.dto.aula.AulaRequest;
import com.alejandro.escuela.dto.aula.AulaResponse;
import com.alejandro.escuela.entities.Aula;
import com.alejandro.escuela.exceptions.ConflictoException;
import com.alejandro.escuela.exceptions.EntidadRelacionadaException;
import com.alejandro.escuela.mappers.AulaMapper;
import com.alejandro.escuela.repositories.AulaRepository;
import com.alejandro.escuela.repositories.GrupoRepository;
import com.alejandro.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AulaServiceImpl implements AulaService {

    private final AulaRepository aulaRepository;
    private final GrupoRepository grupoRepository;
    private final AulaMapper aulaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AulaResponse> listar() {

        log.info("Listando todos los alumnos...");

        return aulaRepository.findAll().stream()
                .map(aulaMapper::entidadAResponse).toList();
    }

    @Override
    public AulaResponse obtenerPorId(Long id) {

        return aulaMapper.entidadAResponse(obtenerAula(id));
    }

    private Aula obtenerAula(Long id){

        return ServiceUtils.obtenerEntidadOException(aulaRepository, id, Aula.class);
    }

    @Override
    public AulaResponse registrar(AulaRequest request) {

        log.info("Registrando nueva aula...");

        validarDatosUnicos(request);

        Aula aula = aulaMapper.requestAEntidad(request);

        aulaRepository.saveAndFlush(aula);
        log.info("Nueva aula {} registrada", aula);


        return aulaMapper.entidadAResponse(aula);
    }

    @Override
    public AulaResponse actualizar(AulaRequest request, Long id) {
        Aula aula = obtenerAula(id);

        log.info("Actualizando aula con id {}", id);

        validarCambiosUnicos(request, id);

        aula.actualizar(
                request.nombre(),
                request.capacidad()
        );

        aulaRepository.saveAndFlush(aula);

        log.info("Datos del aula {} actualizados", aula.getNombre());
        return aulaMapper.entidadAResponse(aula);
    }


    @Override
    public void eliminar(Long id) {
        Aula aula = obtenerAula(id);

        log.info("Eliminando aula con id{}:", id);

        if (grupoRepository.existsByAulaId(id))
            throw new EntidadRelacionadaException("No se puede eliminar aula ya que tiene grupos asignados");
        aulaRepository.delete(aula);
        aulaRepository.flush();
    }

    private void validarDatosUnicos(AulaRequest request) {

        log.info("Validando  nombre único...");
        if (aulaRepository.existsByNombreIgnoreCase(request.nombre().trim()))
            throw new ConflictoException("Ya existe una aula registrada con el nombre: " + request.nombre());
    }


    private void validarCambiosUnicos(AulaRequest request, Long id) {

        log.info("Validando cambio en nombre único...");

        if (aulaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id))
            throw new ConflictoException("Ya existe una aula con el nombre: " + request.nombre());
    }

}
