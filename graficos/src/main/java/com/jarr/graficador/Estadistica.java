package com.jarr.graficador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utilidades para calcular estadisticas sobre listas de enteros.
 */
public final class Estadistica {

    private Estadistica() {
    }

    /**
     * Calcula la media aritmetica de los datos.
     *
     * @param datos lista de valores
     * @return media aritmetica
     */
    public static double media(List<Integer> datos) {
        validarDatos(datos);

        double suma = 0.0;
        for (int dato : datos) {
            suma += dato;
        }
        return suma / datos.size();
    }

    /**
     * Calcula la desviacion estandar poblacional de los datos.
     *
     * @param datos lista de valores
     * @return desviacion estandar poblacional
     */
    public static double desviacionEstandar(List<Integer> datos) {
        validarDatos(datos);

        double media = media(datos);
        double sumaCuadrados = 0.0;
        for (int dato : datos) {
            double diferencia = dato - media;
            sumaCuadrados += diferencia * diferencia;
        }
        return Math.sqrt(sumaCuadrados / datos.size());
    }

    /**
     * Calcula el valor minimo de los datos.
     *
     * @param datos lista de valores
     * @return valor minimo
     */
    public static int minimo(List<Integer> datos) {
        validarDatos(datos);

        int minimo = datos.get(0);
        for (int i = 1; i < datos.size(); i++) {
            if (datos.get(i) < minimo) {
                minimo = datos.get(i);
            }
        }
        return minimo;
    }

    /**
     * Calcula el valor maximo de los datos.
     *
     * @param datos lista de valores
     * @return valor maximo
     */
    public static int maximo(List<Integer> datos) {
        validarDatos(datos);

        int maximo = datos.get(0);
        for (int i = 1; i < datos.size(); i++) {
            if (datos.get(i) > maximo) {
                maximo = datos.get(i);
            }
        }
        return maximo;
    }

    /**
     * Calcula el primer cuartil mediante interpolacion lineal.
     *
     * @param datos lista de valores
     * @return primer cuartil
     */
    public static double q1(List<Integer> datos) {
        return cuartil(datos, 1);
    }

    /**
     * Calcula la mediana mediante interpolacion lineal.
     *
     * @param datos lista de valores
     * @return segundo cuartil
     */
    public static double q2(List<Integer> datos) {
        return cuartil(datos, 2);
    }

    /**
     * Calcula el tercer cuartil mediante interpolacion lineal.
     *
     * @param datos lista de valores
     * @return tercer cuartil
     */
    public static double q3(List<Integer> datos) {
        return cuartil(datos, 3);
    }

    private static void validarDatos(List<Integer> datos) {
        if (datos == null || datos.isEmpty()) {
            throw new IllegalArgumentException("La lista de datos no puede ser null ni estar vacia");
        }
    }

    private static double cuartil(List<Integer> datos, int k) {
        validarDatos(datos);

        List<Integer> ordenados = new ArrayList<>(datos);
        Collections.sort(ordenados);

        int n = ordenados.size();
        double h = (k / 4.0) * (n - 1);
        int i = (int) Math.floor(h);
        double f = h - i;

        int actual = ordenados.get(i);
        if (i + 1 >= n) {
            return actual;
        }

        int siguiente = ordenados.get(i + 1);
        return actual + f * (siguiente - actual);
    }
}
