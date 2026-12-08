package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import domain.Cliente;


public class ClienteDAO {

    // Insertar un cliente
    public static void insertarCliente(Cliente cliente)
            throws SQLException {

        String sql = """
            INSERT INTO clientes
            (idCliente, nombre, apellidos, dni, telefono,
             email, direccion, clienteFrecuente)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, cliente.getIdCliente());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getApellidos());
            ps.setString(4, cliente.getDni());
            ps.setString(5, cliente.getTelefono());
            ps.setString(6, cliente.getEmail());
            ps.setString(7, cliente.getDireccion());
            ps.setBoolean(8, cliente.isClienteFrecuente());

            ps.executeUpdate();
        }
    }

    // Obtener todos los clientes
    public static List<Cliente> obtenerClientes()
            throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM clientes";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente(
                    rs.getInt("idCliente"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("dni"),
                    rs.getString("telefono"),
                    rs.getString("email"),
                    rs.getString("direccion")
                );

                cliente.setClienteFrecuente(
                    rs.getBoolean("clienteFrecuente")
                );

                clientes.add(cliente);
            }
        }

        return clientes;
    }

    // Modificar un cliente existente
    public static void modificarCliente(Cliente cliente)
            throws SQLException {

        String sql = """
            UPDATE clientes
            SET nombre = ?, apellidos = ?, dni = ?,
                telefono = ?, email = ?, direccion = ?,
                clienteFrecuente = ?
            WHERE idCliente = ?
            """;

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getDni());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getEmail());
            ps.setString(6, cliente.getDireccion());
            ps.setBoolean(7, cliente.isClienteFrecuente());
            ps.setInt(8, cliente.getIdCliente());

            ps.executeUpdate();
        }
    }

    // Eliminar un cliente
    public static void eliminarCliente(int idCliente)
            throws SQLException {

        String sql = "DELETE FROM clientes WHERE idCliente = ?";

        try (Connection conexion = ConexionSQLite.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            ps.executeUpdate();
        }
    }
}