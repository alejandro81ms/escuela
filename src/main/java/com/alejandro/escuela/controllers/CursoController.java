package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.curso.CursoRequest;
import com.alejandro.escuela.dto.curso.CursoResponse;
import com.alejandro.escuela.entities.Curso;
import com.alejandro.escuela.services.aulas.AulaService;
import com.alejandro.escuela.services.cursos.CursoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cursos")
@Tag(name = "API Curso", description = "Métodos para la gestión de cursos")

public class CursoController extends CrudController<CursoRequest, CursoResponse, CursoService>{
    public CursoController(CursoService service){
        super(service);
    }
}

