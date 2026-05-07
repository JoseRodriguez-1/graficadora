package com.jarr.graficador;

import java.io.File;
import java.util.Locale;

/**
 * Fabrica de fuentes de datos segun el tipo de archivo.
 */
public final class FuenteDatosFactory {

    private FuenteDatosFactory() {
    }

    public static FuenteDatos paraArchivo(File archivo) {
        String nombre = archivo.getName();
        String nombreMinusculas = nombre.toLowerCase(Locale.ROOT);

        if (nombreMinusculas.endsWith(".csv")) {
            return new FuenteCSV();
        }
        if (nombreMinusculas.endsWith(".db") || nombreMinusculas.endsWith(".sqlite")) {
            return new FuenteSQLite();
        }

        throw new IllegalArgumentException("Formato de archivo no soportado: " + nombre);
    }
}
