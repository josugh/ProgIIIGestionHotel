package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import domain.ServicioHabitacion;

public class ServicioDAO {

    // Insertar un servicio
    public static void insertarServicio(ServicioHabitacion servicio)
            throws SQLException {

        String sql = """
            INSERT INTO servicios (idServicio, nombre, precio)
            VALUES (?, ?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, servicio.getIdServicio());
            ps.setString(2, servicio.getNombre());
            ps.setDouble(3, servicio.getPrecio());

            ps.executeUpdate();
        }
    }

    // Obtener todos los servicios
    public static List<ServicioHabitacion> obtenerServicios()
            throws SQLException {

        List<ServicioHabitacion> servicios = new ArrayList<>();

        String sql = "SELECT * FROM servicios ORDER BY idServicio";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                servicios.add(new ServicioHabitacion(
                    rs.getInt("idServicio"),
                    rs.getString("nombre"),
                    rs.getDouble("precio")
                ));
            }
        }

        return servicios;
    }
}