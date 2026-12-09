package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import db.CargaCSV;
import db.ClienteDAO;
import db.ConexionSQLite;
import db.ConsumoDAO;
import db.CrearTablas;
import db.EmpleadoDAO;
import db.FacturaDAO;
import db.HabitacionesDAO;
import db.IncidenciaDAO;
import db.ReservaDAO;
import db.ServicioDAO;

public class Hotel {

    private List<Empleado> empleados = new ArrayList<>();
    private List<Habitacion> habitaciones = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();
    private List<Reserva> reservas = new ArrayList<>();
    private List<IncidenciasHabitacion> incidencias = new ArrayList<>();
    private List<ServicioHabitacion> servicios = new ArrayList<>();

    // CONSTRUCTOR
    public Hotel() {

        try {

            CrearTablas.crearTablas();

            inicializarBaseDatos();

            habitaciones.addAll(HabitacionesDAO.obtenerHabitaciones());

            inicializarDatosExtra();

            habitaciones.sort((a, b) -> a.getNumero() - b.getNumero());

            clientes.addAll(ClienteDAO.obtenerClientes());

            reservas.addAll(
                ReservaDAO.obtenerReservas(clientes, habitaciones)
            );

            empleados.addAll(EmpleadoDAO.obtenerEmpleados());

            ConsumoDAO.cargarConsumos(reservas, servicios);

            FacturaDAO.cargarFacturas(reservas);

            recalcularEstados();

            HabitacionesDAO.guardarEstados(habitaciones);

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

    // DATOS INICIALES DE EMPLEADOS, SERVICIOS E INCIDENCIAS
    private void inicializarDatosExtra() throws SQLException {

        if (EmpleadoDAO.obtenerEmpleados().isEmpty()) {

            EmpleadoDAO.insertarEmpleado(new Empleado(
                1, "Administrador", "admin", "1234",
                TipoEmpleado.GERENCIA));

            EmpleadoDAO.insertarEmpleado(new Empleado(
                2, "Recepción", "recepcion", "1234",
                TipoEmpleado.RECEPCION));

            EmpleadoDAO.insertarEmpleado(new Empleado(
                3, "Administración", "administracion", "1234",
                TipoEmpleado.ADMINISTRACION));
        }

        if (ServicioDAO.obtenerServicios().isEmpty()) {

            ServicioDAO.insertarServicio(
                new ServicioHabitacion(1, "Desayuno", 12.50));
            ServicioDAO.insertarServicio(
                new ServicioHabitacion(2, "Aparcamiento", 15));
            ServicioDAO.insertarServicio(
                new ServicioHabitacion(3, "Lavandería", 10));
            ServicioDAO.insertarServicio(
                new ServicioHabitacion(4, "Minibar", 8));
            ServicioDAO.insertarServicio(
                new ServicioHabitacion(5, "Spa", 25));
        }

        // Incidencias de prueba y datos de los CSV (solo la primera vez)
        if (!estaInicializado(2)) {

            LocalDate hoy = LocalDate.now();

            Habitacion h202 = buscarHabitacion(202);

            if (h202 != null) {

                IncidenciaDAO.insertarIncidencia(
                    new IncidenciasHabitacion(1, h202,
                        "No funciona el aire acondicionado",
                        hoy.minusDays(3), false));

                IncidenciaDAO.insertarIncidencia(
                    new IncidenciasHabitacion(2, h202,
                        "Bombilla fundida en el baño",
                        hoy.minusDays(40), true));
            }

            CargaCSV.cargarHabitaciones(habitaciones);
            CargaCSV.cargarIncidencias(habitaciones, 3);
            insertarDatosAmpliados();

            marcarInicializado(2);
        }
    }
    
    // MÁS CLIENTES, RESERVAS, CONSUMOS Y UNA FACTURA DE EJEMPLO
    private void insertarDatosAmpliados() throws SQLException {

        LocalDate hoy = LocalDate.now();

        try (Connection conexion = ConexionSQLite.conectar()) {

            conexion.setAutoCommit(false);

            try (Statement st = conexion.createStatement();
                 PreparedStatement psReserva = conexion.prepareStatement("""
                     INSERT OR IGNORE INTO reservas
                     (idReserva, idCliente, numeroHabitacion,
                      fechaEntrada, fechaSalida, numeroHuespedes,
                      estadoReserva)
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                     """);
                 PreparedStatement psConsumo = conexion.prepareStatement("""
                     INSERT INTO consumos
                     (idReserva, idServicio, cantidad, fecha, observaciones)
                     VALUES (?, ?, ?, ?, '')
                     """);
                 PreparedStatement psFactura = conexion.prepareStatement("""
                     INSERT OR IGNORE INTO facturas
                     (idFactura, idReserva, fecha, importeHabitacion,
                      importeExtras, descuento, total, pagada)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                     """)) {

                st.executeUpdate("""
                    INSERT OR IGNORE INTO clientes
                    (idCliente, nombre, apellidos, dni,
                     telefono, email, direccion, clienteFrecuente)
                    VALUES
                    (4, 'Jon', 'Etxeberria Lasa', '44556677C',
                     '633777888', 'jon@mail.com', 'Getxo', 1),

                    (5, 'Maite', 'Goikoetxea Ruiz', '55667788D',
                     '644888999', 'maite@mail.com', 'Bilbao', 0),

                    (6, 'Pablo', 'Sánchez Gil', '66778899E',
                     '655999000', 'pablo@mail.com', 'Madrid', 0),

                    (7, 'Lucía', 'Fernández Mora', '77889900F',
                     '666000111', 'lucia@mail.com', 'Santander', 1),

                    (8, 'Iker', 'Arrieta Uribe', '88990011G',
                     '677111222', 'iker@mail.com', 'Durango', 0)
                    """);

                // id, cliente, habitación, entrada, salida, huéspedes, estado
                Object[][] datos = {
                    { 4, 4, 203, hoy.minusDays(10), hoy.minusDays(7), 2, "FINALIZADA" },
                    { 5, 5, 205, hoy.plusDays(5), hoy.plusDays(8), 3, "CONFIRMADA" },
                    { 6, 6, 302, hoy.plusDays(2), hoy.plusDays(4), 2, "PENDIENTE" },
                    { 7, 7, 401, hoy.minusDays(3), hoy.plusDays(2), 4, "EN_CURSO" },
                    { 8, 8, 105, hoy.minusDays(20), hoy.minusDays(18), 1, "CANCELADA" },
                    { 9, 1, 404, hoy.plusDays(10), hoy.plusDays(13), 3, "CONFIRMADA" }
                };

                for (Object[] d : datos) {

                    psReserva.setInt(1, (int) d[0]);
                    psReserva.setInt(2, (int) d[1]);
                    psReserva.setInt(3, (int) d[2]);
                    psReserva.setString(4, d[3].toString());
                    psReserva.setString(5, d[4].toString());
                    psReserva.setInt(6, (int) d[5]);
                    psReserva.setString(7, (String) d[6]);
                    psReserva.executeUpdate();
                }

                // reserva, servicio, cantidad
                int[][] consumos = {
                    { 4, 1, 4 }, { 4, 2, 3 },
                    { 7, 5, 2 }, { 7, 4, 1 }, { 7, 1, 4 }
                };

                for (int[] c : consumos) {

                    psConsumo.setInt(1, c[0]);
                    psConsumo.setInt(2, c[1]);
                    psConsumo.setInt(3, c[2]);
                    psConsumo.setString(4, hoy.minusDays(1).toString());
                    psConsumo.executeUpdate();
                }

                // Factura de la reserva finalizada: 3 noches x 85 € + extras
                psFactura.setInt(1, 4);
                psFactura.setInt(2, 4);
                psFactura.setString(3, hoy.minusDays(7).toString());
                psFactura.setDouble(4, 255);
                psFactura.setDouble(5, 95);
                psFactura.setDouble(6, 10);
                psFactura.setDouble(7, 315);
                psFactura.setBoolean(8, true);
                psFactura.executeUpdate();

                conexion.commit();

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    // COMPROBAR SI UNA PARTE DE LA BASE DE DATOS YA SE HA CARGADO
    private boolean estaInicializado(int id) throws SQLException {

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(
                 "SELECT id FROM inicializacion WHERE id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void marcarInicializado(int id) throws SQLException {

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(
                 "INSERT OR IGNORE INTO inicializacion (id) VALUES (?)")) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // RECALCULAR EL ESTADO DE LAS HABITACIONES
    public void recalcularEstados() {

        for (Habitacion h : habitaciones) {
            h.cambiarEstado(estadoCorrecto(h));
        }
    }

    private EstadoHabitacion estadoCorrecto(Habitacion h) {

        for (IncidenciasHabitacion inc : incidencias) {

            if (inc.getHabitacion() == h && !inc.isResuelta()) {
                return EstadoHabitacion.MANTENIMIENTO;
            }
        }

        boolean reservada = false;

        for (Reserva r : reservas) {

            if (r.getHabitacion() == h
                    && r.getEstadoReserva() == EstadoReserva.EN_CURSO) {

                return EstadoHabitacion.OCUPADA;
            }

            if (r.getHabitacion() == h
                    && r.getEstadoReserva().esModificable()) {

                reservada = true;
            }
        }

        return reservada
            ? EstadoHabitacion.RESERVADA
            : EstadoHabitacion.DISPONIBLE;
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

    // INICIAR SESIÓN CONSULTANDO LA BASE DE DATOS
    public Empleado iniciarSesion(
            String usuario, String password) {

        try {

            Empleado guardado = EmpleadoDAO.buscarPorUsuario(usuario);

            if (guardado == null
                    || !guardado.validarCredenciales(usuario, password)) {

                return null;
            }

            for (Empleado e : empleados) {

                if (e.getIdEmpleado() == guardado.getIdEmpleado()) {
                    return e;
                }
            }

            empleados.add(guardado);

            return guardado;

        } catch (SQLException ex) {

            for (Empleado e : empleados) {

                if (e.validarCredenciales(usuario, password)) {
                    return e;
                }
            }

            return null;
        }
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

    public List<ServicioHabitacion> getServicios() {
        return servicios;
    }
}