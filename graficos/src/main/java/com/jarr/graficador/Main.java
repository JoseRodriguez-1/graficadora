package com.jarr.graficador;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        List<Integer> datos = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        System.out.println("Datos: " + datos);
        System.out.println("Media: " + Estadistica.media(datos));
        System.out.println("Desv. est.: " + Estadistica.desviacionEstandar(datos));
        System.out.println("Mínimo: " + Estadistica.minimo(datos));
        System.out.println("Máximo: " + Estadistica.maximo(datos));
        System.out.println("Q1: " + Estadistica.q1(datos));
        System.out.println("Q2 (mediana): " + Estadistica.q2(datos));
        System.out.println("Q3: " + Estadistica.q3(datos));

        List<RegistroDato> registros = LectorDatos.leer(new java.io.File("datos_prueba.csv"));
        List<Integer> valoresA = registros.stream()
            .filter(r -> r.getCategoria() == 'A')
            .map(RegistroDato::getValor)
            .toList();

        System.out.println("\nCategoría A: " + valoresA);
        System.out.println("Media A: " + Estadistica.media(valoresA));
        System.out.println("Q2 A: " + Estadistica.q2(valoresA));
    }

    
}