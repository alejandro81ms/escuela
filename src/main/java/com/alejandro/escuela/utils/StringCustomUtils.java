package com.alejandro.escuela.utils;

import com.alejandro.escuela.exceptions.DatoInvalidoException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StringCustomUtils {

    private static final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    public static String localDateAString(LocalDate fecha) {
        return fecha == null ? null : fecha.format(formato);
    }

    public static <T> void validarDatoVacioGenerico(T texto, String mensaje){
        if (texto == null){
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarNoVacio(String texto, String mensaje){
        if (texto == null || texto.isBlank())
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarTamanio(String texto, Integer min, Integer max, String mensaje) {
        validarNoVacio(texto, mensaje);

        int longitud = texto.trim().length();
        if (longitud < min || longitud > max)
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarFormato(String texto, String formato, String mensaje) {
        if (texto == null || !texto.trim().matches(formato))
            throw new DatoInvalidoException(mensaje);
    }

    public static String normalizarTexto(String texto){
        return texto.toLowerCase()
                .replace("á", "a").replace("é", "e")
                .replace("í", "i").replace("ó", "o")
                .replace("ú", "u").replace("ü", "u")
                .replace("ñ", "n");

    }

    public static void validarValorUnico(){

    }
}
