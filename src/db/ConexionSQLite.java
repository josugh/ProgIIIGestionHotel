package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

import domain.Configuracion;

public class ConexionSQLite {

    private static final Logger LOGGER =
            Logger.getLogger(ConexionSQLite.class.getName());

    // La ruta de la base de datos se lee de config.properties
    private static final String URL =
            "jdbc:sqlite:" + Configuracion.rutaBaseDatos();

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

            LOGGER.info("Conexión realizada correctamente");

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error de conexión", e);
        }
    }
}