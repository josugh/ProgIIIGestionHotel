package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Habitacion;
import domain.IncidenciasHabitacion;

public class IncidenciaDAO {

	//Insertar una incidencia
	public static void insertarIncidencia(IncidenciasHabitacion inc) throws SQLException {
		String sql = "INSERT INTO incidencias (idIncidencia, numeroHabitacion, descripcion, fechaApertura, resuelta, fechaResolucion) VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, inc.getIdIncidencia());
			ps.setInt(2, inc.getHabitacion().getNumero());
			ps.setString(3, inc.getDescripcion());
			ps.setString(4, inc.getFechaApertura().toString());
			ps.setInt(5, inc.isResuelta() ? 1 : 0);
			ps.setString(6, inc.getFechaResolucion() == null ? null : inc.getFechaResolucion().toString());
			ps.executeUpdate();
		}
	}

	//Obtener una incidencia (para verla)
	public static List<IncidenciasHabitacion> obtenerIncidencias(List<Habitacion> habitaciones) throws SQLException {
		List<IncidenciasHabitacion> lista = new ArrayList<>();
		String sql = "SELECT idIncidencia, numeroHabitacion, descripcion, fechaApertura, resuelta, fechaResolucion FROM incidencias ORDER BY idIncidencia";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Habitacion h = buscar(habitaciones, rs.getInt("numeroHabitacion"));
				if (h == null) {
					continue;
				}
				IncidenciasHabitacion inc = new IncidenciasHabitacion(rs.getInt("idIncidencia"), h, rs.getString("descripcion"),
						LocalDate.parse(rs.getString("fechaApertura")), rs.getInt("resuelta") == 1);
				String fechaResolucion = rs.getString("fechaResolucion");
				if (fechaResolucion != null) {
					inc.setFechaResolucion(LocalDate.parse(fechaResolucion));
				}
				lista.add(inc);
			}
		}
		return lista;
	}

	//Funcion auxiliar para poder buscar una incidencia por numero
	private static Habitacion buscar(List<Habitacion> habitaciones, int numero) {
		for (Habitacion h : habitaciones) {
			if (h.getNumero() == numero) {
				return h;
			}
		}
		return null;
	}

	//Resolver una incidencia
	public static void resolverIncidencia(IncidenciasHabitacion inc) throws SQLException {
		String sql = "UPDATE incidencias SET resuelta = 1, fechaResolucion = ? WHERE idIncidencia = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			LocalDate fecha = inc.getFechaResolucion() == null ? LocalDate.now() : inc.getFechaResolucion();
			ps.setString(1, fecha.toString());
			ps.setInt(2, inc.getIdIncidencia());
			ps.executeUpdate();
		}
	}

	//Modificar una incidencia
	public static void modificarIncidencia(IncidenciasHabitacion inc) throws SQLException {
		String sql = "UPDATE incidencias SET descripcion = ? WHERE idIncidencia = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, inc.getDescripcion());
			ps.setInt(2, inc.getIdIncidencia());
			ps.executeUpdate();
		}
	}

	//Elimiar una incidencia
	public static void eliminarIncidencia(int idIncidencia) throws SQLException {
		String sql = "DELETE FROM incidencias WHERE idIncidencia = ?";
		try (Connection con = ConexionSQLite.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, idIncidencia);
			ps.executeUpdate();
		}
	}
}