package db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// GENERADO CON IA
public class CrearTablas {

    public static void crearTablas() throws SQLException {

        String sqlClientes = """
            CREATE TABLE IF NOT EXISTS clientes (
                idCliente INTEGER PRIMARY KEY,
                nombre TEXT NOT NULL,
                apellidos TEXT NOT NULL,
                dni TEXT NOT NULL UNIQUE,
                telefono TEXT,
                email TEXT,
                direccion TEXT,
                clienteFrecuente INTEGER DEFAULT 0
            )
            """;

        String sqlHabitaciones = """
            CREATE TABLE IF NOT EXISTS habitaciones (
                numero INTEGER PRIMARY KEY,
                planta INTEGER,
                tipo TEXT NOT NULL,
                precioNoche REAL,
                estado TEXT NOT NULL
            )
            """;

        String sqlReservas = """
            CREATE TABLE IF NOT EXISTS reservas (
                idReserva INTEGER PRIMARY KEY,
                idCliente INTEGER NOT NULL,
                numeroHabitacion INTEGER NOT NULL,
                fechaEntrada TEXT NOT NULL,
                fechaSalida TEXT NOT NULL,
                numeroHuespedes INTEGER,
                estadoReserva TEXT NOT NULL,
                FOREIGN KEY (idCliente)
                    REFERENCES clientes(idCliente),
                FOREIGN KEY (numeroHabitacion)
                    REFERENCES habitaciones(numero)
            )
            """;

        
        String sqlEmpleados = """
            CREATE TABLE IF NOT EXISTS empleados (
                idEmpleado INTEGER PRIMARY KEY,
                nombre TEXT NOT NULL,
                usuario TEXT NOT NULL UNIQUE,
                passwordHash TEXT NOT NULL,
                tipo TEXT NOT NULL
            )
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             Statement st = conexion.createStatement()) {

            st.executeUpdate(sqlEmpleados);
            st.executeUpdate(sqlClientes);
            st.executeUpdate(sqlHabitaciones);
            st.executeUpdate(sqlReservas);

            System.out.println("Tablas creadas correctamente");
        }
    }

    // Comprobar la creación de tablas
    public static void main(String[] args) {

        try {
            crearTablas();
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}