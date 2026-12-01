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
import java.time.format.DateTimeParseException;

@Entity
@Table(name = "HORARIOS")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HORARIO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA",  nullable = false)
    private DiaSemana diaSemana;

    @Column(name = "HORA_INICIO", length = 5, nullable = false)
    private String horaInicio;

    @Column(name = "HORA_FIN", length = 5, nullable = false)
    private String horaFin;

    public static void validarDatos(Grupo grupo, DiaSemana diaSemana, String horaInicio, String horaFin) {
        StringCustomUtils.validarDatoVacioGenerico(grupo, "El grupo es requerido");
        StringCustomUtils.validarDatoVacioGenerico(diaSemana, "El día es requerido");
        LocalTime inicio = leerHora(horaInicio);
        LocalTime fin = leerHora(horaFin);
        if (!fin.isAfter(inicio)) {
            throw new DatoInvalidoException("La hora de fin debe ser posterior a la hora de inicio");
        }
    }

    private static LocalTime leerHora(String hora) {
        if (hora == null || hora.length() != 5) {
            throw new DatoInvalidoException("La hora debe tener formato HH:mm");
        }
        try {
            return LocalTime.parse(hora);
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("La hora debe tener formato HH:mm");
        }
    }

    public void actualizar(Grupo grupo, DiaSemana diaSemana, String horaInicio, String horaFin) {
        validarDatos(grupo, diaSemana, horaInicio, horaFin);

        this.grupo = grupo;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public static Horario crear(Grupo grupo, DiaSemana diaSemana, String horaInicio, String horaFin) {
        validarDatos(grupo, diaSemana, horaInicio, horaFin);

        return Horario.builder()
                .grupo(grupo)
                .diaSemana(diaSemana)
                .horaInicio(horaInicio)
                .horaFin(horaFin)
                .build();
    }
}
