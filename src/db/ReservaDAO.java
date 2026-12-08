package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Cliente;
import domain.Habitacion;
import domain.Reserva;
import domain.EstadoReserva;


public class ReservaDAO {

    // Insertar una reserva
    public static void insertarReserva(Reserva reserva)
            throws SQLException {

        String sql = """
            INSERT INTO reservas
            (idReserva, idCliente, numeroHabitacion,
             fechaEntrada, fechaSalida, numeroHuespedes,
             estadoReserva)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, reserva.getIdReserva());
            ps.setInt(2, reserva.getCliente().getIdCliente());
            ps.setInt(3, reserva.getHabitacion().getNumero());
            ps.setString(4, reserva.getFechaEntrada().toString());
            ps.setString(5, reserva.getFechaSalida().toString());
            ps.setInt(6, reserva.getNumeroHuespedes());
            ps.setString(7, reserva.getEstadoReserva().name());

            ps.executeUpdate();
        }
    }

    // Obtener todas las reservas
    public static List<Reserva> obtenerReservas(
            List<Cliente> clientes,
            List<Habitacion> habitaciones) throws SQLException {

        List<Reserva> reservas = new ArrayList<>();

        String sql = "SELECT * FROM reservas";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = buscarCliente(
                    clientes, rs.getInt("idCliente")
                );

                Habitacion habitacion = buscarHabitacion(
                    habitaciones, rs.getInt("numeroHabitacion")
                );

                if (cliente == null || habitacion == null) {
                    throw new SQLException(
                        "No se encuentra el cliente o la habitación"
                    );
                }

                Reserva reserva = new Reserva(
                    rs.getInt("idReserva"),
                    cliente,
                    habitacion,
                    LocalDate.parse(rs.getString("fechaEntrada")),
                    LocalDate.parse(rs.getString("fechaSalida")),
                    rs.getInt("numeroHuespedes")
                );

                reserva.setEstadoReserva(
                    EstadoReserva.valueOf(
                        rs.getString("estadoReserva")
                    )
                );

                reservas.add(reserva);
            }
        }

        return reservas;
    }

    // Modificar una reserva
    public static void modificarReserva(Reserva reserva)
            throws SQLException {

        String sql = """
            UPDATE reservas
            SET idCliente = ?, numeroHabitacion = ?,
                fechaEntrada = ?, fechaSalida = ?,
                numeroHuespedes = ?, estadoReserva = ?
            WHERE idReserva = ?
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, reserva.getCliente().getIdCliente());
            ps.setInt(2, reserva.getHabitacion().getNumero());
            ps.setString(3, reserva.getFechaEntrada().toString());
            ps.setString(4, reserva.getFechaSalida().toString());
            ps.setInt(5, reserva.getNumeroHuespedes());
            ps.setString(6, reserva.getEstadoReserva().name());
            ps.setInt(7, reserva.getIdReserva());

            ps.executeUpdate();
        }
    }

    // Eliminar una reserva
    public static void eliminarReserva(int idReserva)
            throws SQLException {

        String sql = "DELETE FROM reservas WHERE idReserva = ?";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            ps.executeUpdate();
        }
    }

    // Buscar un cliente por su identificador
    private static Cliente buscarCliente(
            List<Cliente> clientes, int idCliente) {

        for (Cliente cliente : clientes) {
            if (cliente.getIdCliente() == idCliente) {
                return cliente;
            }
        }

        return null;
    }

    // Buscar una habitación por su número
    private static Habitacion buscarHabitacion(
            List<Habitacion> habitaciones, int numero) {

        for (Habitacion habitacion : habitaciones) {
            if (habitacion.getNumero() == numero) {
                return habitacion;
            }
        }

        return null;
    }
}