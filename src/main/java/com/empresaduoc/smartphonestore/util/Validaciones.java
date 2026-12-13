package com.empresaduoc.smartphonestore.util;

import com.empresaduoc.smartphonestore.exception.ValidacionException;

import java.util.List;

public final class Validaciones {

    private Validaciones() { }

    public static String textoObligatorio(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException(campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static String textoObligatorio(String valor, String campo, int largoMaximo)
            throws ValidacionException {
        String texto = textoObligatorio(valor, campo);
        if (texto.length() > largoMaximo) {
            throw new ValidacionException(campo + " no puede superar los " + largoMaximo + " caracteres.");
        }
        return texto;
    }

    public static int enRango(int valor, int min, int max, String campo) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException(campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static double enRango(double valor, double min, double max, String campo)
            throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException(campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static <T> T enLista(T valor, List<T> opciones, String campo) throws ValidacionException {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException(campo + " debe ser una de estas opciones: " + opciones + ".");
        }
        return valor;
    }
}
