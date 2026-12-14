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

    // Insertar un empleado (se guarda el hash, nunca la contraseña en claro)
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

    // Buscar un empleado por su usuario (lo usa Hotel.iniciarSesion)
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
    public static void modificarEmpleado(int idEmpleado, String nombre,
            String usuario, String passwordHash, TipoEmpleado tipo)
            throws SQLException {

        String sql = """
            UPDATE empleados
            SET nombre = ?, usuario = ?, passwordHash = ?, tipo = ?
            WHERE idEmpleado = ?
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, usuario);
            ps.setString(3, passwordHash);
            ps.setString(4, tipo.name());
            ps.setInt(5, idEmpleado);

            ps.executeUpdate();
        }
    }

    // Modificar un empleado a partir del objeto (lo usa VentanaEmpleados)
    public static void modificarEmpleado(Empleado empleado)
            throws SQLException {

        modificarEmpleado(empleado.getIdEmpleado(), empleado.getNombre(),
                empleado.getUsuario(), empleado.getPasswordHash(), empleado.getTipo());
    }

    // Eliminar un empleado por su id
    public static void eliminarEmpleado(int idEmpleado)
            throws SQLException {

        String sql = "DELETE FROM empleados WHERE idEmpleado = ?";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idEmpleado);

            ps.executeUpdate();
        }
    }

    // Comprobar si ya existe un usuario
    public static boolean existeUsuario(String usuario)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM empleados WHERE LOWER(usuario) = LOWER(?)";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Login contra la BD (equivale a logInUser, pero comparando hashes)
    public static Empleado login(String usuario, String password)
            throws SQLException {

        String sql = "SELECT * FROM empleados WHERE usuario = ? AND passwordHash = ?";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, Empleado.hashear(password));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerEmpleado(rs) : null;
            }
        }
    }

    // Si la tabla está vacía, mete los dos empleados de prueba
    public static void insertarEmpleadosPorDefecto()
            throws SQLException {

        if (!obtenerEmpleados().isEmpty()) {
            return;
        }

        insertarEmpleado(new Empleado(1, "Administrador", "admin", "1234", TipoEmpleado.GERENCIA));
        insertarEmpleado(new Empleado(2, "Recepción", "recepcion", "1234", TipoEmpleado.RECEPCION));
    }

        // Convierte la fila actual del ResultSet en un Empleado
    private static Empleado leerEmpleado(ResultSet rs)
            throws SQLException {

        return Empleado.desdeBD(
            rs.getInt("idEmpleado"),
            rs.getString("nombre"),
            rs.getString("usuario"),
            rs.getString("passwordHash"),
            TipoEmpleado.valueOf(rs.getString("tipo"))
        );
    }
}