package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import db.ConexionSQLite;
import db.CrearTablas;
import db.ClienteDAO;
import db.ReservaDAO;

public class Hotel {

    private List<Empleado> empleados = new ArrayList<>();
    private List<Habitacion> habitaciones = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();
    private List<Reserva> reservas = new ArrayList<>();
    private List<IncidenciasHabitacion> incidencias = new ArrayList<>();

    // CONSTRUCTOR
    public Hotel() {

        try {

            CrearTablas.crearTablas();

            inicializarBaseDatos();

            clientes.addAll(ClienteDAO.obtenerClientes());

            cargarHabitaciones();

            reservas.addAll(
                ReservaDAO.obtenerReservas(clientes, habitaciones)
            );

            cargarDatosPrueba();

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al cargar los datos del hotel", e
            );
        }
    }

    // INICIALIZAR LA BASE DE DATOS
    private void inicializarBaseDatos() throws SQLException {

        try (Connection conexion = ConexionSQLite.conectar();
             Statement st = conexion.createStatement()) {

            conexion.setAutoCommit(false);

            try {

                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS inicializacion (
                        id INTEGER PRIMARY KEY
                    )
                    """);

                boolean inicializada;

                try (ResultSet rs = st.executeQuery(
                        "SELECT id FROM inicializacion WHERE id = 1")) {

                    inicializada = rs.next();
                }

                if (!inicializada) {

                    boolean baseVacia =
                        tablaVacia(st, "clientes")
                        && tablaVacia(st, "habitaciones")
                        && tablaVacia(st, "reservas");

                    if (tablaVacia(st, "habitaciones")) {
                        insertarHabitacionesPrueba(st);
                    }

                    if (baseVacia) {
                        insertarClientesPrueba(st);
                        insertarReservasPrueba(conexion);
                    }

                    st.executeUpdate(
                        "INSERT INTO inicializacion (id) VALUES (1)"
                    );
                }

                conexion.commit();

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    // COMPROBAR SI UNA TABLA ESTÁ VACÍA
    private boolean tablaVacia(Statement st, String tabla)
            throws SQLException {

        try (ResultSet rs = st.executeQuery(
                "SELECT COUNT(*) FROM " + tabla)) {

            return rs.next() && rs.getInt(1) == 0;
        }
    }

    // INSERTAR HABITACIONES DE PRUEBA
    private void insertarHabitacionesPrueba(Statement st)
            throws SQLException {

        st.executeUpdate("""
            INSERT INTO habitaciones
            (numero, planta, tipo, precioNoche, estado)
            VALUES
            (101, 1, 'INDIVIDUAL', 50, 'DISPONIBLE'),
            (102, 1, 'DOBLE', 80, 'OCUPADA'),
            (103, 1, 'DOBLE', 80, 'RESERVADA'),
            (201, 2, 'INDIVIDUAL', 55, 'DISPONIBLE'),
            (202, 2, 'DOBLE', 85, 'MANTENIMIENTO'),
            (301, 3, 'SUITE', 150, 'OCUPADA')
            """);
    }

    // INSERTAR CLIENTES DE PRUEBA
    private void insertarClientesPrueba(Statement st)
            throws SQLException {

        st.executeUpdate("""
            INSERT INTO clientes
            (idCliente, nombre, apellidos, dni,
             telefono, email, direccion, clienteFrecuente)
            VALUES
            (1, 'Ana', 'García López', '12345678Z',
             '600111222', 'ana@mail.com', 'Bilbao', 0),

            (2, 'Luis', 'Martínez Ruiz', '87654321X',
             '611333444', 'luis@mail.com', 'Donostia', 0),

            (3, 'Carla', 'Rodríguez Sanz', '11223344B',
             '622555666', 'carla@mail.com', 'Vitoria', 0)
            """);
    }

    // INSERTAR RESERVAS DE PRUEBA
    private void insertarReservasPrueba(Connection conexion)
            throws SQLException {

        LocalDate hoy = LocalDate.now();

        String sql = """
            INSERT INTO reservas
            (idReserva, idCliente, numeroHabitacion,
             fechaEntrada, fechaSalida, numeroHuespedes,
             estadoReserva)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            // Primera reserva
            ps.setInt(1, 1);
            ps.setInt(2, 2);
            ps.setInt(3, 102);
            ps.setString(4, hoy.minusDays(2).toString());
            ps.setString(5, hoy.plusDays(1).toString());
            ps.setInt(6, 2);
            ps.setString(7, "EN_CURSO");

            ps.executeUpdate();

            // Segunda reserva
            ps.setInt(1, 2);
            ps.setInt(2, 1);
            ps.setInt(3, 103);
            ps.setString(4, hoy.toString());
            ps.setString(5, hoy.plusDays(3).toString());
            ps.setInt(6, 2);
            ps.setString(7, "CONFIRMADA");

            ps.executeUpdate();

            // Tercera reserva
            ps.setInt(1, 3);
            ps.setInt(2, 3);
            ps.setInt(3, 301);
            ps.setString(4, hoy.minusDays(1).toString());
            ps.setString(5, hoy.plusDays(2).toString());
            ps.setInt(6, 1);
            ps.setString(7, "EN_CURSO");

            ps.executeUpdate();
        }
    }

    // CARGAR HABITACIONES DE LA BASE DE DATOS
    private void cargarHabitaciones() throws SQLException {

        String sql = "SELECT * FROM habitaciones";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Habitacion habitacion = new Habitacion(

                    rs.getInt("numero"),

                    rs.getInt("planta"),

                    TipoHabitacion.valueOf(
                        rs.getString("tipo")
                    ),

                    rs.getDouble("precioNoche"),

                    EstadoHabitacion.valueOf(
                        rs.getString("estado")
                    )
                );

                habitaciones.add(habitacion);
            }
        }
    }

    // DATOS DE PRUEBA PENDIENTES DE PERSISTENCIA
    private void cargarDatosPrueba() {

        empleados.add(
            new Empleado(
                1,
                "Administrador",
                "admin",
                "1234",
                TipoEmpleado.GERENCIA
            )
        );

        empleados.add(
            new Empleado(
                2,
                "Recepción",
                "recepcion",
                "1234",
                TipoEmpleado.RECEPCION
            )
        );

        LocalDate hoy = LocalDate.now();

        Habitacion h202 = buscarHabitacion(202);

        if (h202 != null) {

            incidencias.add(
                new IncidenciasHabitacion(
                    1,
                    h202,
                    "No funciona el aire acondicionado",
                    hoy.minusDays(3),
                    false
                )
            );

            incidencias.add(
                new IncidenciasHabitacion(
                    2,
                    h202,
                    "Bombilla fundida en el baño",
                    hoy.minusDays(40),
                    true
                )
            );
        }
    }

    // OBTENER HABITACIONES LIBRES ENTRE DOS FECHAS
    public List<Habitacion> habitacionesLibres(
            LocalDate entrada, LocalDate salida) {

        List<Habitacion> libres = new ArrayList<>();

        for (Habitacion h : habitaciones) {

            if (h.getEstado() != EstadoHabitacion.MANTENIMIENTO
                    && estaLibre(h, entrada, salida)) {

                libres.add(h);
            }
        }

        return libres;
    }

    // COMPROBAR SI UNA HABITACIÓN ESTÁ LIBRE
    public boolean estaLibre(
            Habitacion h, LocalDate entrada, LocalDate salida) {

        for (Reserva r : reservas) {

            if (r.getHabitacion() == h && !r.estaCancelada()
                    && entrada.isBefore(r.getFechaSalida())
                    && salida.isAfter(r.getFechaEntrada())) {

                return false;
            }
        }

        return true;
    }

    // COMPROBAR SI UNA HABITACIÓN TIENE RESERVAS ACTIVAS
    public boolean tieneReservasActivas(Habitacion h) {

        for (Reserva r : reservas) {

            EstadoReserva estado = r.getEstadoReserva();

            if (r.getHabitacion() == h
                    && (estado == EstadoReserva.PENDIENTE
                    || estado == EstadoReserva.CONFIRMADA
                    || estado == EstadoReserva.EN_CURSO)) {

                return true;
            }
        }

        return false;
    }

    // INICIAR SESIÓN
    public Empleado iniciarSesion(
            String usuario, String password) {

        for (Empleado e : empleados) {

            if (e.validarCredenciales(usuario, password)) {
                return e;
            }
        }

        return null;
    }

    // BUSCAR HABITACIÓN
    public Habitacion buscarHabitacion(int numero) {

        for (Habitacion h : habitaciones) {

            if (h.getNumero() == numero) {
                return h;
            }
        }

        return null;
    }

    // CONTAR HABITACIONES SEGÚN SU ESTADO
    public int contarHabitaciones(EstadoHabitacion estado) {

        int total = 0;

        for (Habitacion h : habitaciones) {

            if (h.getEstado() == estado) {
                total++;
            }
        }

        return total;
    }

    // GETTERS
    public List<Empleado> getEmpleados() {
        return empleados;
    }

    public List<Habitacion> getHabitaciones() {
        return habitaciones;
    }

    public List<Cliente> getClientes() {
        return clientes;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    public List<IncidenciasHabitacion> getIncidencias() {
        return incidencias;
    }
}