package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

//GENERADO CON IA
public class ConexionSQLite {

    private static final String URL = "jdbc:sqlite:hotel.db";

    // Establecer conexión con la base de datos
    public static Connection conectar() throws SQLException {
        Connection conexion = DriverManager.getConnection(URL);

        try (Statement st = conexion.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }

        return conexion;
    }

    // Comprobar que la conexión funciona
    public static void main(String[] args) {

        try (Connection conexion = conectar()) {

            System.out.println("Conexión realizada correctamente");

        } catch (SQLException e) {

            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}