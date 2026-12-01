package com.alejandro.escuela.entities;

import com.alejandro.escuela.exceptions.DatoInvalidoException;
import com.alejandro.escuela.utils.StringCustomUtils;
import com.alejandro.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "CALIFICACIONES")
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CALIFICACION")
    private Long id;

    @Column(name = "CALIFICACION", nullable = false)
    private BigDecimal calificacion;

    @Builder.Default
    @Column(name = "FECHA_REGISTRO", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_INSCRIPCION", nullable = false, unique = true)
    private Inscripcion inscripcion;

    public static void validarDatos(Inscripcion inscripcion, BigDecimal calificacion) {
        StringCustomUtils.validarDatoVacioGenerico(inscripcion, "La inscripción es requerida");
        ValoresNumericosUtils.validarNumeroRequerido(calificacion, "La calificación es requerida");
        if (calificacion.compareTo(BigDecimal.ZERO) < 0 || calificacion.compareTo(BigDecimal.TEN) > 0
                || calificacion.stripTrailingZeros().scale() > 1) {
            throw new DatoInvalidoException("La calificación debe estar entre 0 y 10 con máximo un decimal");
        }
    }

    public void actualizar(Inscripcion inscripcion, BigDecimal calificacion) {
        validarDatos(inscripcion, calificacion);

        this.inscripcion = inscripcion;
        this.calificacion = calificacion;
    }

    public static Calificacion crear(Inscripcion inscripcion, BigDecimal calificacion) {
        validarDatos(inscripcion, calificacion);

        return Calificacion.builder()
                .inscripcion(inscripcion)
                .calificacion(calificacion)
                .build();
    }
}
