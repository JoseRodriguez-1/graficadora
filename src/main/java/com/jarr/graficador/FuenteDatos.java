package com.jarr.graficador;

import java.io.File;
import java.util.List;

public interface FuenteDatos {
    /**
     * Carga registros desde el archivo dado.
     *
     * @throws Exception si hay error de lectura, formato invalido,
     *         o el archivo no cumple con las restricciones del dominio.
     */
    List<RegistroDato> cargar(File archivo) throws Exception;
}
