package com.jarr.graficador;

import java.io.File;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Directorio actual: " + System.getProperty("user.dir"));
        
        File csv = new File("datos_prueba.csv");
        System.out.println("Buscando CSV en: " + csv.getAbsolutePath());
        System.out.println("¿Existe? " + csv.exists());
        
        List<RegistroDato> datos = LectorDatos.leer(csv);
        System.out.println("Total de registros: " + datos.size());
        datos.forEach(System.out::println);
    }
}