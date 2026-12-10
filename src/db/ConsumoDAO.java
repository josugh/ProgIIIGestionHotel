package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import domain.ConsumoHabitacion;
import domain.Reserva;
import domain.ServicioHabitacion;

public class ConsumoDAO {

    // Insertar un consumo y guardar en él el id generado
    public static void insertarConsumo(ConsumoHabitacion consumo)
            throws SQLException {

        String sql = """
            INSERT INTO consumos
            (idReserva, idServicio, cantidad, fecha, observaciones)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, consumo.getReserva().getIdReserva());
            ps.setInt(2, consumo.getServicio().getIdServicio());
            ps.setInt(3, consumo.getCantidad());
            ps.setString(4, consumo.getFecha().toString());
            ps.setString(5, consumo.getObservaciones());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    consumo.setIdConsumo(rs.getInt(1));
                }
            }
        }
    }

    // Cargar los consumos y añadirlos a su reserva
    public static void cargarConsumos(List<Reserva> reservas,
            List<ServicioHabitacion> servicios) throws SQLException {

        String sql = "SELECT * FROM consumos ORDER BY idConsumo";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Reserva reserva = buscarReserva(
                    reservas, rs.getInt("idReserva"));

                ServicioHabitacion servicio = buscarServicio(
                    servicios, rs.getInt("idServicio"));

                if (reserva == null || servicio == null) {
                    continue;
                }

                reserva.getConsumos().add(new ConsumoHabitacion(
                    rs.getInt("idConsumo"),
                    reserva,
                    servicio,
                    rs.getInt("cantidad"),
                    LocalDate.parse(rs.getString("fecha")),
                    rs.getString("observaciones")
                ));
            }
        }
    }

    // Eliminar un consumo
    public static void eliminarConsumo(int idConsumo)
            throws SQLException {

        String sql = "DELETE FROM consumos WHERE idConsumo = ?";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idConsumo);

            ps.executeUpdate();
        }
    }

    private static Reserva buscarReserva(List<Reserva> reservas, int id) {

        for (Reserva r : reservas) {
            if (r.getIdReserva() == id) {
                return r;
            }
        }

        return null;
    }

    private static ServicioHabitacion buscarServicio(
            List<ServicioHabitacion> servicios, int id) {

        for (ServicioHabitacion s : servicios) {
            if (s.getIdServicio() == id) {
                return s;
            }
        }

        return null;
    }
}