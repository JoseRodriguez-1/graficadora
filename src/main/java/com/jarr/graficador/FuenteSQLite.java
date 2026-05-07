package com.jarr.graficador;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Fuente de datos basada en archivos SQLite.
 */
public final class FuenteSQLite implements FuenteDatos {

    private static final String SQL_SELECCIONAR = "SELECT categoria, valor FROM datos ORDER BY id";

    @Override
    public List<RegistroDato> cargar(File archivo) throws Exception {
        Class.forName("org.sqlite.JDBC");

        List<RegistroDato> registros = new ArrayList<>();
        Set<Character> categorias = new HashSet<>();
        String url = "jdbc:sqlite:" + archivo.getAbsolutePath();

        try (Connection connection = DriverManager.getConnection(url);
                PreparedStatement statement = connection.prepareStatement(SQL_SELECCIONAR);
                ResultSet resultSet = statement.executeQuery()) {

            int numeroFila = 0;
            while (resultSet.next()) {
                numeroFila++;

                String categoriaTexto = resultSet.getString("categoria");
                if (categoriaTexto == null || categoriaTexto.length() != 1
                        || !Character.isLetter(categoriaTexto.charAt(0))
                        || !Character.isUpperCase(categoriaTexto.charAt(0))) {
                    throw new IllegalArgumentException(
                            "Fila " + numeroFila + ": la categoria debe ser una sola letra mayuscula entre A y Z");
                }

                char categoria = categoriaTexto.charAt(0);
                int valor = resultSet.getInt("valor");
                if (valor < 0 || valor > 60) {
                    throw new IllegalArgumentException(
                            "Fila " + numeroFila + ": el valor debe estar entre 0 y 60");
                }

                categorias.add(categoria);
                if (categorias.size() > 2) {
                    throw new IllegalArgumentException(
                            "Fila " + numeroFila + ": el archivo contiene mas de dos categorias diferentes");
                }

                registros.add(new RegistroDato(categoria, valor));
            }
        } catch (SQLException e) {
            throw new IllegalArgumentException(
                    "El archivo no contiene una tabla 'datos' con la estructura esperada", e);
        }

        return registros;
    }
}
