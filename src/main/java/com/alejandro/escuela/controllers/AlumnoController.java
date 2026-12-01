package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.alumno.AlumnoRequest;
import com.alejandro.escuela.dto.alumno.AlumnoResponse;
import com.alejandro.escuela.services.alumnos.AlumnoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alumnos")
@Tag(name = "API Alumnos", description = "Métodos para la gestión de alumnos")
public class AlumnoController extends CrudController<AlumnoRequest, AlumnoResponse, AlumnoService>{

    public AlumnoController(AlumnoService service){
        super(service);
    }
}
