package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Cliente;
import domain.Habitacion;
import domain.Reserva;
import domain.EstadoHabitacion;
import domain.TipoHabitacion;

// GENERADO CON IA
public class PruebaReservaDAO {

    public static void main(String[] args) {

        try {

            CrearTablas.crearTablas();

            // 1. Crear un cliente de prueba
            Cliente cliente = new Cliente(
                9999,
                "Laura",
                "Garcia",
                "PRUEBA999",
                "666123456",
                "laura@gmail.com",
                "Bilbao"
            );

            ClienteDAO.insertarCliente(cliente);

            // 2. Crear una habitación de prueba
            Habitacion habitacion = new Habitacion(
                999,
                1,
                TipoHabitacion.DOBLE,
                80.0,
                EstadoHabitacion.DISPONIBLE
            );

            insertarHabitacionPrueba(habitacion);

            // 3. Crear e insertar una reserva
            Reserva reserva = new Reserva(
                9999,
                cliente,
                habitacion,
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 15),
                2
            );

            ReservaDAO.insertarReserva(reserva);

            System.out.println("Reserva insertada correctamente");

            // 4. Preparar las listas
            List<Cliente> clientes = ClienteDAO.obtenerClientes();

            List<Habitacion> habitaciones = new ArrayList<>();
            habitaciones.add(habitacion);

            // 5. Consultar las reservas
            System.out.println("\nLISTA DE RESERVAS:");

            for (Reserva r : ReservaDAO.obtenerReservas(
                    clientes, habitaciones)) {

                System.out.println(r);
            }

            // 6. Modificar la reserva
            reserva.modificarFechas(
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 20)
            );

            reserva.setNumeroHuespedes(1);

            ReservaDAO.modificarReserva(reserva);

            System.out.println("\nReserva modificada correctamente");

            for (Reserva r : ReservaDAO.obtenerReservas(
                    clientes, habitaciones)) {

                System.out.println(r);
                System.out.println("Huespedes: "
                        + r.getNumeroHuespedes());
                System.out.println("Noches: "
                        + r.calcularNoches());
            }

            // 7. Eliminar la reserva
            ReservaDAO.eliminarReserva(9999);

            System.out.println("\nReserva eliminada correctamente");

            System.out.println("\nLISTA FINAL DE RESERVAS:");

            for (Reserva r : ReservaDAO.obtenerReservas(
                    clientes, habitaciones)) {

                System.out.println(r);
            }

            // 8. Eliminar los datos de prueba
            ClienteDAO.eliminarCliente(9999);
            eliminarHabitacionPrueba(999);

            System.out.println("\nPrueba finalizada correctamente");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Insertar temporalmente una habitación
    private static void insertarHabitacionPrueba(
            Habitacion habitacion) throws SQLException {

        String sql = """
            INSERT INTO habitaciones
            (numero, planta, tipo, precioNoche, estado)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, habitacion.getNumero());
            ps.setInt(2, habitacion.getPlanta());
            ps.setString(3, habitacion.getTipo().name());
            ps.setDouble(4, habitacion.getPrecioNoche());
            ps.setString(5, habitacion.getEstado().name());

            ps.executeUpdate();
        }
    }

    // Eliminar la habitación de prueba
    private static void eliminarHabitacionPrueba(int numero)
            throws SQLException {

        String sql = "DELETE FROM habitaciones WHERE numero = ?";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, numero);
            ps.executeUpdate();
        }
    }
}