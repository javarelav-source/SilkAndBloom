package cl.duoc.silkybloom.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/silk_and_bloom";

    private static final String USUARIO =
            System.getenv().getOrDefault("DB_USUARIO", "root");

    private static final String CONTRASENA =
            System.getenv().getOrDefault("DB_CONTRASENA", "");

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL, USUARIO, CONTRASENA
        );
    }
}