package com.alejandro.escuela.entities;

import com.alejandro.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GRUPOS", uniqueConstraints = @UniqueConstraint(
        name = "GRUPO_CU_MA_AU_PE_UK", columnNames = {"ID_CURSO", "ID_MAESTRO", "ID_AULA", "PERIODO"}))
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Grupo {

    public static final String FORMATO_PERIODO = "^\\d{4}-(0[1-9]|1[0-2])$";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_GRUPO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CURSO", nullable = false)
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_MAESTRO", nullable = false)
    private Maestro maestro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_AULA", nullable = false)
    private Aula aula;

    @Column(name = "PERIODO", length = 20, nullable = false)
    private String periodo;

    @OneToMany(mappedBy = "grupo", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @Builder.Default
    private List<Horario> horarios = new ArrayList<>();


    public static void validarDatos(Curso curso, Maestro maestro, Aula aula) {
        StringCustomUtils.validarDatoVacioGenerico(curso, "El curso es requerido");
        StringCustomUtils.validarDatoVacioGenerico(maestro, "El maestro es requerido");
        StringCustomUtils.validarDatoVacioGenerico(aula, "El aula es requerida");

    }


    public static void validarPeriodo(String periodo) {

        StringCustomUtils.validarFormato(periodo, FORMATO_PERIODO,
                "El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01");
    }


    public void actualizar(String periodo){
        validarPeriodo(periodo);

        this.periodo = periodo.trim();
    }


    public static Grupo crear(String periodo){
        validarPeriodo(periodo);

        return Grupo.builder()
                .periodo(periodo.trim())
                .build();
    }


    public void asignar(Curso curso, Maestro maestro, Aula aula){

        validarDatos(curso, maestro, aula);

        this.curso = curso;
        this.maestro = maestro;
        this.aula = aula;
    }


    public void agregarHorario(Horario horario) {

        StringCustomUtils.validarDatoVacioGenerico(
                horario, "El horario es requerido");

        horario.asignarGrupo(this);

        this.horarios.add(horario);
    }


}
