package com.jarr.graficador;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utilidades para leer registros desde un archivo CSV.
 */
public final class LectorDatos {

    private LectorDatos() {
    }

    /**
     * Lee un archivo CSV y construye la lista de registros validada.
     *
     * @param archivo archivo CSV de entrada
     * @return lista de registros leidos
     * @throws IOException si ocurre un error de lectura
     */
    public static List<RegistroDato> leer(File archivo) throws IOException {
        List<String> lineas = Files.readAllLines(archivo.toPath(), StandardCharsets.UTF_8);
        List<RegistroDato> registros = new ArrayList<>();
        Set<Character> categorias = new HashSet<>();

        for (int i = 1; i < lineas.size(); i++) {
            int numeroLinea = i + 1;
            String linea = lineas.get(i);
            String[] columnas = linea.split(",", -1);

            if (columnas.length != 2) {
                throw new IllegalArgumentException(
                        "Linea " + numeroLinea + ": se esperaban exactamente 2 columnas");
            }

            String categoriaTexto = columnas[0].trim();
            if (categoriaTexto.length() != 1 || !Character.isUpperCase(categoriaTexto.charAt(0))
                    || !Character.isLetter(categoriaTexto.charAt(0))) {
                throw new IllegalArgumentException(
                        "Linea " + numeroLinea + ": la categoria debe ser una sola letra mayuscula entre A y Z");
            }

            char categoria = categoriaTexto.charAt(0);

            int valor;
            try {
                valor = Integer.parseInt(columnas[1].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Linea " + numeroLinea + ": el valor debe ser un entero entre 0 y 60", e);
            }

            if (valor < 0 || valor > 60) {
                throw new IllegalArgumentException(
                        "Linea " + numeroLinea + ": el valor debe estar entre 0 y 60");
            }

            categorias.add(categoria);
            if (categorias.size() > 2) {
                throw new IllegalArgumentException(
                        "Linea " + numeroLinea + ": el archivo contiene mas de dos categorias diferentes");
            }

            registros.add(new RegistroDato(categoria, valor));
        }

        return registros;
    }
}
