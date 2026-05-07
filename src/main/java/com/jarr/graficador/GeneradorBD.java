package com.jarr.graficador;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Herramienta independiente para generar una base SQLite con datos de prueba.
 */
public final class GeneradorBD {

    private static final String[] CATEGORIAS = {
        "A", "G", "A", "G", "A", "G", "A", "G", "A", "G",
        "A", "G", "A", "G", "A", "G", "A", "G", "A", "G",
        "A", "G", "A", "G", "A", "G", "A", "G", "A", "G",
        "A", "G", "A", "G", "A", "G", "A", "G", "A", "G"
    };

    private static final int[] VALORES = {
        23, 12, 14, 22, 8, 35, 45, 18, 30, 27,
        5, 40, 32, 15, 19, 28, 42, 33, 11, 21,
        36, 9, 25, 44, 17, 31, 50, 24, 7, 38,
        29, 16, 41, 26, 13, 47, 34, 20, 3, 37
    };

    private static final String SQL_CREAR_TABLA =
            "CREATE TABLE datos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "categoria TEXT NOT NULL CHECK(length(categoria) = 1), "
                    + "valor INTEGER NOT NULL CHECK(valor >= 0 AND valor <= 60)"
                    + ")";

    private static final String SQL_INSERTAR = "INSERT INTO datos (categoria, valor) VALUES (?, ?)";
    private static final String SQL_CONTAR = "SELECT COUNT(*) FROM datos";

    private GeneradorBD() {
    }

    public static void main(String[] args) {
        File archivo = resolverArchivo(args);

        try {
            recrearArchivo(archivo);
            generarBase(archivo);
        } catch (SQLException e) {
            System.err.println("Error SQL al generar la base de datos: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("No se encontro el driver SQLite org.sqlite.JDBC en el classpath.");
        } catch (IllegalStateException e) {
            System.err.println(e.getMessage());
        }
    }

    private static File resolverArchivo(String[] args) {
        String ruta = args.length > 0 ? args[0] : "datos_prueba.db";
        return new File(ruta).getAbsoluteFile();
    }

    private static void recrearArchivo(File archivo) {
        File directorioPadre = archivo.getParentFile();
        if (directorioPadre != null && !directorioPadre.exists() && !directorioPadre.mkdirs()) {
            throw new IllegalStateException(
                    "No se pudo crear el directorio para la base de datos: " + directorioPadre.getAbsolutePath());
        }

        if (archivo.exists() && !archivo.delete()) {
            throw new IllegalStateException(
                    "No se pudo sobrescribir el archivo existente: " + archivo.getAbsolutePath());
        }
    }

    private static void generarBase(File archivo) throws SQLException, ClassNotFoundException {
        Class.forName("org.sqlite.JDBC");

        String url = "jdbc:sqlite:" + archivo.getAbsolutePath();
        try (Connection connection = DriverManager.getConnection(url)) {
            connection.setAutoCommit(false);

            try {
                crearTabla(connection);
                insertarDatos(connection);
                connection.commit();
            } catch (SQLException e) {
                rollbackSeguro(connection);
                throw new SQLException("No se pudo crear o poblar la base de datos: " + e.getMessage(), e);
            }

            int totalRegistros = contarRegistros(connection);
            System.out.println("Archivo creado: " + archivo.getAbsolutePath());
            System.out.println("Registros insertados: " + totalRegistros);
        }
    }

    private static void crearTabla(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(SQL_CREAR_TABLA);
        }
    }

    private static void insertarDatos(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_INSERTAR)) {
            for (int i = 0; i < VALORES.length; i++) {
                statement.setString(1, CATEGORIAS[i]);
                statement.setInt(2, VALORES[i]);
                statement.executeUpdate();
            }
        }
    }

    private static int contarRegistros(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SQL_CONTAR);
                ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            throw new SQLException("No se pudo obtener el conteo de registros insertados.");
        }
    }

    private static void rollbackSeguro(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            System.err.println("No se pudo revertir la transaccion: " + rollbackError.getMessage());
        }
    }
}
