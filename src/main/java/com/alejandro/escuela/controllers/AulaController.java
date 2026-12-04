package com.alejandro.escuela.controllers;


import com.alejandro.escuela.dto.aula.AulaRequest;
import com.alejandro.escuela.dto.aula.AulaResponse;
import com.alejandro.escuela.services.aulas.AulaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aulas")
@Tag(name = "API Aulas", description = "Métodos para la gestión de aulas")
public class AulaController extends CrudController<AulaRequest, AulaResponse, AulaService>{
    public AulaController(AulaService service){
        super(service);
    }
}
