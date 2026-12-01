package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import com.alejandro.escuela.utils.StringCustomUtils;
import com.alejandro.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CURSOS")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CURSO", precision = 10)
    private Long id;

    @Column(name = "NOMBRE", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    @Column(name = "CREDITOS",  nullable = false)
    private Integer creditos;


    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Grupo> grupos = new ArrayList<>();

    public static void validarDatos(String nombre, String descripcion, Integer creditos) {
        StringCustomUtils.validarNoVacio(nombre, "El nombre es requerido");
        StringCustomUtils.validarTamanio(nombre, 3, 100, "El nombre debe tener entre 3 y 100 caracteres");

        if (descripcion != null) {
            StringCustomUtils.validarTamanio(descripcion, 10, 200, "La descripción debe tener entre 10 y 200 caracteres");
        }

        ValoresNumericosUtils.validarNumeroRequerido(creditos, "Los créditos son requeridos");
        ValoresNumericosUtils.validarEnteroPositivo(creditos, "Créditos debe ser mayor a 0");
        ValoresNumericosUtils.validarMaximo(creditos, 99, "Los créditos deben ser como máximo 99");
    }

    public void actualizar(String nombre, String descripcion, Integer creditos) {
        validarDatos(nombre, descripcion, creditos);

        this.nombre = nombre.trim();
        this.descripcion = descripcion == null ? null : descripcion.trim();
        this.creditos = creditos;
    }

    public static Curso crear(String nombre, String descripcion, Integer creditos) {
        validarDatos(nombre, descripcion, creditos);

        return Curso.builder()
                .nombre(nombre.trim())
                .descripcion(descripcion == null ? null : descripcion.trim())
                .creditos(creditos)
                .build();
    }
}
