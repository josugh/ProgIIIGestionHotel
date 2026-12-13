package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.EstadoHabitacion;
import domain.Habitacion;
import domain.TipoHabitacion;

public class HabitacionesDAO {

	//Insertar una habitación
	public static void insertarHabitacion(Habitacion h) throws SQLException {
		String sql = "INSERT INTO habitaciones (numero, planta, tipo, precioNoche, estado) VALUES (?, ?, ?, ?, ?)";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getNumero());
			ps.setInt(2, h.getPlanta());
			ps.setString(3, h.getTipo().name());
			ps.setDouble(4, h.getPrecioNoche());
			ps.setString(5, h.getEstado().name());
			ps.executeUpdate();
		}
	}

	//Obtener todas las habitaciones
	public static List<Habitacion> obtenerHabitaciones() throws SQLException {
		List<Habitacion> lista = new ArrayList<>();
		String sql = "SELECT numero, planta, tipo, precioNoche, estado FROM habitaciones ORDER BY numero";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(leer(rs));
			}
		}
		return lista;
	}

	//Consultar una habitación por su número
	public static Habitacion consultarHabitacion(int numero) throws SQLException {
		String sql = "SELECT numero, planta, tipo, precioNoche, estado FROM habitaciones WHERE numero = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, numero);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? leer(rs) : null;
			}
		}
	}

	//Modificar una habitación y guardar el cambio de precio en el historial
	public static void modificarHabitacion(Habitacion h) throws SQLException {
		String sqlHistorial = "INSERT INTO historialTarifas (numeroHabitacion, precioAnterior, precioNuevo, fecha) "
				+ "SELECT numero, precioNoche, ?, ? FROM habitaciones WHERE numero = ? AND precioNoche <> ?";
		String sql = "UPDATE habitaciones SET planta = ?, tipo = ?, precioNoche = ?, estado = ? WHERE numero = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement psHistorial = con.prepareStatement(sqlHistorial); PreparedStatement ps = con.prepareStatement(sql)) {
			con.setAutoCommit(false);
			try {
				psHistorial.setDouble(1, h.getPrecioNoche());
				psHistorial.setString(2, LocalDate.now().toString());
				psHistorial.setInt(3, h.getNumero());
				psHistorial.setDouble(4, h.getPrecioNoche());
				psHistorial.executeUpdate();
				ps.setInt(1, h.getPlanta());
				ps.setString(2, h.getTipo().name());
				ps.setDouble(3, h.getPrecioNoche());
				ps.setString(4, h.getEstado().name());
				ps.setInt(5, h.getNumero());
				ps.executeUpdate();
				con.commit();
			} catch (SQLException e) {
				con.rollback();
				throw e;
			}
		}
	}

	//Guardar el estado de una habitación
	public static void guardarEstado(Habitacion h) throws SQLException {
		String sql = "UPDATE habitaciones SET estado = ? WHERE numero = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, h.getEstado().name());
			ps.setInt(2, h.getNumero());
			ps.executeUpdate();
		}
	}

	//Guardar el estado de todas las habitaciones de una vez
	public static void guardarEstados(List<Habitacion> habitaciones) throws SQLException {
		String sql = "UPDATE habitaciones SET estado = ? WHERE numero = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			for (Habitacion h : habitaciones) {
				ps.setString(1, h.getEstado().name());
				ps.setInt(2, h.getNumero());
				ps.addBatch();
			}
			ps.executeBatch();
		}
	}

	//Cambiar el precio de todas las habitaciones de un tipo
	public static int actualizarPrecioPorTipo(TipoHabitacion tipo, double precio) throws SQLException {
		String sqlHistorial = "INSERT INTO historialTarifas (numeroHabitacion, precioAnterior, precioNuevo, fecha) "
				+ "SELECT numero, precioNoche, ?, ? FROM habitaciones WHERE tipo = ? AND precioNoche <> ?";
		String sql = "UPDATE habitaciones SET precioNoche = ? WHERE tipo = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement psHistorial = con.prepareStatement(sqlHistorial); PreparedStatement ps = con.prepareStatement(sql)) {
			con.setAutoCommit(false);
			try {
				psHistorial.setDouble(1, precio);
				psHistorial.setString(2, LocalDate.now().toString());
				psHistorial.setString(3, tipo.name());
				psHistorial.setDouble(4, precio);
				psHistorial.executeUpdate();
				ps.setDouble(1, precio);
				ps.setString(2, tipo.name());
				int filas = ps.executeUpdate();
				con.commit();
				return filas;
			} catch (SQLException e) {
				con.rollback();
				throw e;
			}
		}
	}

	//Obtener el historial de tarifas de una habitación
	public static List<Object[]> obtenerHistorialTarifas(int numero) throws SQLException {
		List<Object[]> filas = new ArrayList<>();
		String sql = "SELECT fecha, precioAnterior, precioNuevo FROM historialTarifas WHERE numeroHabitacion = ? ORDER BY idCambio DESC";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, numero);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					filas.add(new Object[] { rs.getString("fecha"), rs.getDouble("precioAnterior"), rs.getDouble("precioNuevo") });
				}
			}
		}
		return filas;
	}

	//Eliminar una habitación
	public static void eliminarHabitacion(int numero) throws SQLException {
		String sql = "DELETE FROM habitaciones WHERE numero = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, numero);
			ps.executeUpdate();
		}
	}

	//Crear una habitación a partir de una fila de la tabla
	private static Habitacion leer(ResultSet rs) throws SQLException {
		return new Habitacion(
				rs.getInt("numero"),
				rs.getInt("planta"),
				TipoHabitacion.valueOf(rs.getString("tipo")),
				rs.getDouble("precioNoche"),
				EstadoHabitacion.valueOf(rs.getString("estado")));
	}
}