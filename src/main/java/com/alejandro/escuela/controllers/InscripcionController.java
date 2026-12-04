package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.inscripcion.InscripcionRequest;
import com.alejandro.escuela.dto.inscripcion.InscripcionResponse;
import com.alejandro.escuela.services.inscripciones.InscripcionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inscripciones")
@Tag(name = "API Inscripciones", description = "Métodos para la gestión de inscripciones")
public class InscripcionController extends CrudController<InscripcionRequest, InscripcionResponse, InscripcionService> {

    public InscripcionController(InscripcionService service) {
        super(service);
    }
}
