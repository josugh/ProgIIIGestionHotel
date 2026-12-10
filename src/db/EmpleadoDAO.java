package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import domain.Empleado;
import domain.TipoEmpleado;

public class EmpleadoDAO {

    // Insertar un empleado (se guarda el hash, nunca la contraseña)
    public static void insertarEmpleado(Empleado empleado)
            throws SQLException {

        String sql = """
            INSERT INTO empleados
            (idEmpleado, nombre, usuario, passwordHash, tipo)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, empleado.getIdEmpleado());
            ps.setString(2, empleado.getNombre());
            ps.setString(3, empleado.getUsuario());
            ps.setString(4, empleado.getPasswordHash());
            ps.setString(5, empleado.getTipo().name());

            ps.executeUpdate();
        }
    }

    // Obtener todos los empleados
    public static List<Empleado> obtenerEmpleados()
            throws SQLException {

        List<Empleado> empleados = new ArrayList<>();

        String sql = "SELECT * FROM empleados ORDER BY idEmpleado";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                empleados.add(leerEmpleado(rs));
            }
        }

        return empleados;
    }

    // Buscar un empleado por su usuario (para el login)
    public static Empleado buscarPorUsuario(String usuario)
            throws SQLException {

        String sql = "SELECT * FROM empleados WHERE usuario = ?";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerEmpleado(rs) : null;
            }
        }
    }

    // Modificar un empleado existente
    public static void modificarEmpleado(Empleado empleado)
            throws SQLException {

        String sql = """
            UPDATE empleados
            SET nombre = ?, usuario = ?, passwordHash = ?, tipo = ?
            WHERE idEmpleado = ?
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getUsuario());
            ps.setString(3, empleado.getPasswordHash());
            ps.setString(4, empleado.getTipo().name());
            ps.setInt(5, empleado.getIdEmpleado());

            ps.executeUpdate();
        }
    }

    // Crear un empleado a partir de una fila de la tabla
    private static Empleado leerEmpleado(ResultSet rs)
            throws SQLException {

        Empleado empleado = new Empleado(
            rs.getInt("idEmpleado"),
            rs.getString("nombre"),
            rs.getString("usuario"),
            "",
            TipoEmpleado.valueOf(rs.getString("tipo"))
        );

        empleado.setPasswordHash(rs.getString("passwordHash"));

        return empleado;
    }
}