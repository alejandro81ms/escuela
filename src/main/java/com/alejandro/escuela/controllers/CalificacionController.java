package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.calificacion.CalificacionRequest;
import com.alejandro.escuela.dto.calificacion.CalificacionResponse;
import com.alejandro.escuela.services.calificaciones.CalificacionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calificaciones")
@Tag(name = "API Calificaciones", description = "Métodos para la gestión de calificaciones")
public class CalificacionController extends CrudController<CalificacionRequest, CalificacionResponse, CalificacionService> {

    public CalificacionController(CalificacionService service) {
        super(service);
    }
}
