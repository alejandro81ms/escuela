package com.alejandro.escuela.entities;

import com.alejandro.escuela.enums.DiaSemana;
import com.alejandro.escuela.exceptions.DatoInvalidoException;
import com.alejandro.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "HORARIOS")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Horario {

    public static final String FORMATO_HORA = "(?:[01][0-9]|2[0-3]):[0-5][0-9]";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HORARIO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA", length = 15, nullable = false)
    private DiaSemana diaSemana;

    @Column(name = "HORA_INICIO", length = 5, nullable = false)
    private String horaInicio;

    @Column(name = "HORA_FIN", length = 5, nullable = false)
    private String horaFin;


    public static void validarDatos(
            Grupo grupo,
            DiaSemana diaSemana,
            String horaInicio,
            String horaFin) {

        StringCustomUtils.validarDatoVacioGenerico(
                grupo, "El grupo es requerido");

        StringCustomUtils.validarDatoVacioGenerico(
                diaSemana, "El día de la semana es requerido");


        StringCustomUtils.validarFormato(horaInicio, FORMATO_HORA, "La hora de inicio debe tener el formato HH:mm");
        StringCustomUtils.validarFormato(horaFin, FORMATO_HORA, "La hora de fin debe tener el formato HH:mm");
        LocalTime inicio = LocalTime.parse(horaInicio.trim());
        LocalTime fin = LocalTime.parse(horaFin.trim());

        if (!fin.isAfter(inicio))
            throw new DatoInvalidoException(
                    "La hora de fin debe ser mayor a la hora de inicio");
    }


    public void actualizar(
            Grupo grupo,
            DiaSemana diaSemana,
            String horaInicio,
            String horaFin) {

        validarDatos(grupo, diaSemana, horaInicio, horaFin);

        this.grupo = grupo;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio.trim();
        this.horaFin = horaFin.trim();
    }


    public static Horario crear(
            Grupo grupo,
            DiaSemana diaSemana,
            String horaInicio,
            String horaFin) {

        validarDatos(grupo, diaSemana, horaInicio, horaFin);

        return Horario.builder()
                .grupo(grupo)
                .diaSemana(diaSemana)
                .horaInicio(horaInicio.trim())
                .horaFin(horaFin.trim())
                .build();
    }


    public String obtenerHorario() {

        return this.diaSemana.getDescripcion() + " "
                + this.horaInicio + " - "
                + this.horaFin;
    }


    public void asignarGrupo(Grupo grupo) {

        StringCustomUtils.validarDatoVacioGenerico(
                grupo, "El grupo es requerido");

        this.grupo = grupo;
    }
}
