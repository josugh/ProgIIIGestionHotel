package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import domain.Factura;
import domain.Reserva;

public class FacturaDAO {

    // Insertar una factura
    public static void insertarFactura(Factura factura)
            throws SQLException {

        String sql = """
            INSERT INTO facturas
            (idFactura, idReserva, fecha, importeHabitacion,
             importeExtras, descuento, total, pagada)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, factura.getIdFactura());
            ps.setInt(2, factura.getReserva().getIdReserva());
            ps.setString(3, factura.getFecha().toString());
            ps.setDouble(4, factura.getImporteHabitacion());
            ps.setDouble(5, factura.getImporteExtras());
            ps.setDouble(6, factura.getDescuento());
            ps.setDouble(7, factura.getTotal());
            ps.setBoolean(8, factura.isPagada());

            ps.executeUpdate();
        }
    }

    // Guardar el descuento, el total y si está pagada
    public static void modificarFactura(Factura factura)
            throws SQLException {

        String sql = """
            UPDATE facturas
            SET descuento = ?, total = ?, pagada = ?
            WHERE idFactura = ?
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setDouble(1, factura.getDescuento());
            ps.setDouble(2, factura.getTotal());
            ps.setBoolean(3, factura.isPagada());
            ps.setInt(4, factura.getIdFactura());

            ps.executeUpdate();
        }
    }

    // Cargar las facturas y asignarlas a su reserva
    public static void cargarFacturas(List<Reserva> reservas)
            throws SQLException {

        String sql = "SELECT * FROM facturas";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                for (Reserva reserva : reservas) {

                    if (reserva.getIdReserva() == rs.getInt("idReserva")) {

                        Factura factura = new Factura(
                            rs.getInt("idFactura"),
                            reserva,
                            LocalDate.parse(rs.getString("fecha")),
                            rs.getDouble("importeHabitacion"),
                            rs.getDouble("importeExtras"),
                            rs.getDouble("descuento")
                        );

                        factura.setPagada(rs.getBoolean("pagada"));

                        reserva.setFactura(factura);
                    }
                }
            }
        }
    }
}