package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.horario.HorarioRequest;
import com.alejandro.escuela.dto.horario.HorarioResponse;
import com.alejandro.escuela.services.horarios.HorarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/horarios")
@Tag(name = "API Horarios", description = "Métodos para la gestión de horarios")
public class HorarioController extends CrudController<HorarioRequest, HorarioResponse, HorarioService> {

    public HorarioController(HorarioService service) {
        super(service);
    }
}
