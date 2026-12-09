package db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CrearTablas {

    private static final Logger LOGGER = Logger.getLogger(CrearTablas.class.getName());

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

        String sqlIncidencias = """
            CREATE TABLE IF NOT EXISTS incidencias (
                idIncidencia INTEGER PRIMARY KEY,
                numeroHabitacion INTEGER NOT NULL,
                descripcion TEXT NOT NULL,
                fechaApertura TEXT NOT NULL,
                resuelta INTEGER NOT NULL,
                fechaResolucion TEXT,
                FOREIGN KEY (numeroHabitacion)
                    REFERENCES habitaciones(numero) ON DELETE CASCADE
            )
            """;

        String sqlHistorialTarifas = """
            CREATE TABLE IF NOT EXISTS historialTarifas (
                idCambio INTEGER PRIMARY KEY AUTOINCREMENT,
                numeroHabitacion INTEGER NOT NULL,
                precioAnterior REAL NOT NULL,
                precioNuevo REAL NOT NULL,
                fecha TEXT NOT NULL,
                FOREIGN KEY (numeroHabitacion)
                    REFERENCES habitaciones(numero) ON DELETE CASCADE
            )
            """;

        String sqlServicios = """
            CREATE TABLE IF NOT EXISTS servicios (
                idServicio INTEGER PRIMARY KEY,
                nombre TEXT NOT NULL,
                precio REAL NOT NULL
            )
            """;

        String sqlFacturas = """
            CREATE TABLE IF NOT EXISTS facturas (
                idFactura INTEGER PRIMARY KEY,
                idReserva INTEGER NOT NULL UNIQUE,
                fecha TEXT NOT NULL,
                importeHabitacion REAL NOT NULL,
                importeExtras REAL NOT NULL,
                descuento REAL NOT NULL,
                total REAL NOT NULL,
                pagada INTEGER NOT NULL,
                FOREIGN KEY (idReserva)
                    REFERENCES reservas(idReserva) ON DELETE CASCADE
            )
            """;

        String sqlConsumos = """
            CREATE TABLE IF NOT EXISTS consumos (
                idConsumo INTEGER PRIMARY KEY AUTOINCREMENT,
                idReserva INTEGER NOT NULL,
                idServicio INTEGER NOT NULL,
                cantidad INTEGER NOT NULL,
                fecha TEXT NOT NULL,
                observaciones TEXT,
                FOREIGN KEY (idReserva)
                    REFERENCES reservas(idReserva) ON DELETE CASCADE,
                FOREIGN KEY (idServicio)
                    REFERENCES servicios(idServicio)
            )
            """;

        String sqlInicializacion = """
            CREATE TABLE IF NOT EXISTS inicializacion (
                id INTEGER PRIMARY KEY
            )
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             Statement st = conexion.createStatement()) {

            st.executeUpdate(sqlClientes);
            st.executeUpdate(sqlHabitaciones);
            st.executeUpdate(sqlReservas);
            st.executeUpdate(sqlEmpleados);
            st.executeUpdate(sqlIncidencias);
            st.executeUpdate(sqlHistorialTarifas);
            st.executeUpdate(sqlServicios);
            st.executeUpdate(sqlFacturas);
            st.executeUpdate(sqlConsumos);
            st.executeUpdate(sqlInicializacion);

            LOGGER.info("Tablas creadas correctamente");
        }
    }

    // Comprobar la creación de tablas
    public static void main(String[] args) {

        try {
            crearTablas();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al crear las tablas", e);
        }
    }
}