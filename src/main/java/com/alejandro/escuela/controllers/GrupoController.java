package com.alejandro.escuela.controllers;

import com.alejandro.escuela.dto.grupo.GrupoRequest;
import com.alejandro.escuela.dto.grupo.GrupoResponse;
import com.alejandro.escuela.services.grupos.GrupoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/grupos")
@Tag(name = "API Grupos", description = "Métodos para la gestión de grupos")
public class GrupoController extends CrudController<GrupoRequest, GrupoResponse, GrupoService>{
    public GrupoController(GrupoService service){
        super(service);
    }
}
