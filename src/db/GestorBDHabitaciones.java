package db;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import domain.EstadoHabitacion;
import domain.EstadoReserva;
import domain.Habitacion;
import domain.Hotel;
import domain.IncidenciasHabitacion;
import domain.Reserva;
import domain.TipoHabitacion;

public class GestorBDHabitaciones {

	private static final Logger LOGGER = Logger.getLogger(GestorBDHabitaciones.class.getName());

	private static final String CARPETA_DATOS = "resources/data";

	private static Hotel hotelCargado;

	private boolean disponible;

	public GestorBDHabitaciones() {
		disponible = crearTablas();
	}

	public boolean isDisponible() {
		return disponible;
	}

	private boolean crearTablas() {
		String sqlHabitacion = "CREATE TABLE IF NOT EXISTS habitacion ("
				+ "numero INTEGER PRIMARY KEY, "
				+ "planta INTEGER NOT NULL, "
				+ "tipo TEXT NOT NULL, "
				+ "precio_noche REAL NOT NULL, "
				+ "estado TEXT NOT NULL)";
		String sqlIncidencia = "CREATE TABLE IF NOT EXISTS incidencia ("
				+ "id INTEGER PRIMARY KEY, "
				+ "numero_habitacion INTEGER NOT NULL, "
				+ "descripcion TEXT NOT NULL, "
				+ "fecha_apertura TEXT NOT NULL, "
				+ "resuelta INTEGER NOT NULL, "
				+ "fecha_resolucion TEXT, "
				+ "FOREIGN KEY (numero_habitacion) REFERENCES habitacion(numero) ON DELETE CASCADE)";
		String sqlHistorial = "CREATE TABLE IF NOT EXISTS historial_tarifa ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "numero_habitacion INTEGER NOT NULL, "
				+ "precio_anterior REAL NOT NULL, "
				+ "precio_nuevo REAL NOT NULL, "
				+ "fecha TEXT NOT NULL, "
				+ "FOREIGN KEY (numero_habitacion) REFERENCES habitacion(numero) ON DELETE CASCADE)";
		try (Connection con = ConexionDB.conectar(); Statement st = con.createStatement()) {
			st.executeUpdate(sqlHabitacion);
			st.executeUpdate(sqlIncidencia);
			st.executeUpdate(sqlHistorial);
			anadirColumnaSiFalta(con, "incidencia", "fecha_resolucion", "TEXT");
			return true;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "No se han podido crear las tablas", e);
			return false;
		}
	}

	private void anadirColumnaSiFalta(Connection con, String tabla, String columna, String tipo) throws SQLException {
		try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabla + ")")) {
			while (rs.next()) {
				if (rs.getString("name").equals(columna)) {
					return;
				}
			}
		}
		try (Statement st = con.createStatement()) {
			st.executeUpdate("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + tipo);
		}
	}

	public synchronized void cargarEn(Hotel hotel) {
		if (!disponible || hotelCargado == hotel) {
			return;
		}
		hotelCargado = hotel;
		List<Habitacion> habitaciones = hotel.getHabitaciones();
		List<IncidenciasHabitacion> incidencias = hotel.getIncidencias();
		List<Habitacion> guardadas = cargarHabitaciones();
		if (guardadas.isEmpty()) {
			for (Habitacion h : habitaciones) {
				insertarHabitacion(h);
			}
			for (IncidenciasHabitacion inc : incidencias) {
				insertarIncidencia(inc);
			}
			cargarHabitacionesCSV(hotel);
			cargarIncidenciasCSV(hotel);
			return;
		}
		for (Habitacion g : guardadas) {
			Habitacion h = hotel.buscarHabitacion(g.getNumero());
			if (h == null) {
				habitaciones.add(g);
			} else {
				h.setPlanta(g.getPlanta());
				h.setTipo(g.getTipo());
				h.setPrecioNoche(g.getPrecioNoche());
				h.cambiarEstado(g.getEstado());
			}
		}
		List<Habitacion> borradas = new ArrayList<>();
		for (Habitacion h : habitaciones) {
			if (buscar(guardadas, h.getNumero()) == null) {
				if (hotel.tieneReservasActivas(h)) {
					insertarHabitacion(h);
				} else {
					borradas.add(h);
				}
			}
		}
		habitaciones.removeAll(borradas);
		incidencias.clear();
		incidencias.addAll(cargarIncidencias(habitaciones));
		for (Habitacion h : habitaciones) {
			h.cambiarEstado(estadoCorrecto(h, hotel));
		}
		guardarEstados(habitaciones);
	}

	private void cargarHabitacionesCSV(Hotel hotel) {
		File fichero = new File(CARPETA_DATOS, "habitaciones.csv");
		if (!fichero.exists()) {
			return;
		}
		try (BufferedReader br = new BufferedReader(new FileReader(fichero, StandardCharsets.UTF_8))) {
			br.readLine();
			String linea;
			while ((linea = br.readLine()) != null) {
				if (linea.isBlank()) {
					continue;
				}
				try {
					String[] campos = linea.split(";");
					int numero = Integer.parseInt(campos[0].trim());
					if (hotel.buscarHabitacion(numero) != null) {
						continue;
					}
					int planta = Integer.parseInt(campos[1].trim());
					TipoHabitacion tipo = TipoHabitacion.valueOf(campos[2].trim().toUpperCase());
					double precio = Double.parseDouble(campos[3].trim().replace(",", "."));
					Habitacion h = new Habitacion(numero, planta, tipo, precio, EstadoHabitacion.DISPONIBLE);
					hotel.getHabitaciones().add(h);
					insertarHabitacion(h);
				} catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
					LOGGER.warning("Línea incorrecta en habitaciones.csv: " + linea);
				}
			}
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "No se ha podido leer habitaciones.csv", e);
		}
	}

	private void cargarIncidenciasCSV(Hotel hotel) {
		File fichero = new File(CARPETA_DATOS, "incidencias.csv");
		if (!fichero.exists()) {
			return;
		}
		int siguienteId = 1;
		for (IncidenciasHabitacion inc : hotel.getIncidencias()) {
			siguienteId = Math.max(siguienteId, inc.getIdIncidencia() + 1);
		}
		try (BufferedReader br = new BufferedReader(new FileReader(fichero, StandardCharsets.UTF_8))) {
			br.readLine();
			String linea;
			while ((linea = br.readLine()) != null) {
				if (linea.isBlank()) {
					continue;
				}
				try {
					String[] campos = linea.split(";");
					Habitacion h = hotel.buscarHabitacion(Integer.parseInt(campos[0].trim()));
					if (h == null) {
						LOGGER.warning("La habitación de esta incidencia no existe: " + linea);
						continue;
					}
					String descripcion = campos[1].trim();
					LocalDate fecha = LocalDate.parse(campos[2].trim());
					boolean resuelta = campos[3].trim().equalsIgnoreCase("si");
					IncidenciasHabitacion inc = new IncidenciasHabitacion(siguienteId++, h, descripcion, fecha, resuelta);
					hotel.getIncidencias().add(inc);
					insertarIncidencia(inc);
					if (!resuelta && h.getEstado() != EstadoHabitacion.OCUPADA) {
						h.cambiarEstado(EstadoHabitacion.MANTENIMIENTO);
						guardarEstado(h);
					}
				} catch (NumberFormatException | DateTimeParseException | ArrayIndexOutOfBoundsException e) {
					LOGGER.warning("Línea incorrecta en incidencias.csv: " + linea);
				}
			}
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "No se ha podido leer incidencias.csv", e);
		}
	}

	private EstadoHabitacion estadoCorrecto(Habitacion h, Hotel hotel) {
		for (IncidenciasHabitacion inc : hotel.getIncidencias()) {
			if (inc.getHabitacion() == h && !inc.isResuelta()) {
				return EstadoHabitacion.MANTENIMIENTO;
			}
		}
		boolean reservada = false;
		for (Reserva r : hotel.getReservas()) {
			if (r.getHabitacion() == h && r.getEstadoReserva() == EstadoReserva.EN_CURSO) {
				return EstadoHabitacion.OCUPADA;
			}
			if (r.getHabitacion() == h && r.getEstadoReserva().esModificable()) {
				reservada = true;
			}
		}
		if (reservada) {
			return EstadoHabitacion.RESERVADA;
		}
		return EstadoHabitacion.DISPONIBLE;
	}

	public Habitacion consultarHabitacion(int numero) {
		String sql = "SELECT numero, planta, tipo, precio_noche, estado FROM habitacion WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, numero);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new Habitacion(
							rs.getInt("numero"),
							rs.getInt("planta"),
							TipoHabitacion.valueOf(rs.getString("tipo")),
							rs.getDouble("precio_noche"),
							EstadoHabitacion.valueOf(rs.getString("estado")));
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al consultar la habitación " + numero, e);
		}
		return null;
	}

	public boolean guardarEstado(Habitacion h) {
		String sql = "UPDATE habitacion SET estado = ? WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, h.getEstado().name());
			ps.setInt(2, h.getNumero());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al guardar el estado de la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public List<Habitacion> cargarHabitaciones() {
		List<Habitacion> lista = new ArrayList<>();
		String sql = "SELECT numero, planta, tipo, precio_noche, estado FROM habitacion ORDER BY numero";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(new Habitacion(
						rs.getInt("numero"),
						rs.getInt("planta"),
						TipoHabitacion.valueOf(rs.getString("tipo")),
						rs.getDouble("precio_noche"),
						EstadoHabitacion.valueOf(rs.getString("estado"))));
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al cargar las habitaciones", e);
		}
		return lista;
	}

	public List<IncidenciasHabitacion> cargarIncidencias(List<Habitacion> habitaciones) {
		List<IncidenciasHabitacion> lista = new ArrayList<>();
		String sql = "SELECT id, numero_habitacion, descripcion, fecha_apertura, resuelta, fecha_resolucion FROM incidencia ORDER BY id";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Habitacion h = buscar(habitaciones, rs.getInt("numero_habitacion"));
				if (h != null) {
					IncidenciasHabitacion inc = new IncidenciasHabitacion(
							rs.getInt("id"),
							h,
							rs.getString("descripcion"),
							LocalDate.parse(rs.getString("fecha_apertura")),
							rs.getInt("resuelta") == 1);
					String fechaResolucion = rs.getString("fecha_resolucion");
					if (fechaResolucion != null) {
						inc.setFechaResolucion(LocalDate.parse(fechaResolucion));
					}
					lista.add(inc);
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al cargar las incidencias", e);
		}
		return lista;
	}

	private Habitacion buscar(List<Habitacion> habitaciones, int numero) {
		for (Habitacion h : habitaciones) {
			if (h.getNumero() == numero) {
				return h;
			}
		}
		return null;
	}

	public boolean insertarHabitacion(Habitacion h) {
		String sql = "INSERT INTO habitacion (numero, planta, tipo, precio_noche, estado) VALUES (?, ?, ?, ?, ?)";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getNumero());
			ps.setInt(2, h.getPlanta());
			ps.setString(3, h.getTipo().name());
			ps.setDouble(4, h.getPrecioNoche());
			ps.setString(5, h.getEstado().name());
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al insertar la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public boolean modificarHabitacion(Habitacion h) {
		String sqlHistorial = "INSERT INTO historial_tarifa (numero_habitacion, precio_anterior, precio_nuevo, fecha) "
				+ "SELECT numero, precio_noche, ?, ? FROM habitacion WHERE numero = ? AND precio_noche <> ?";
		String sql = "UPDATE habitacion SET planta = ?, tipo = ?, precio_noche = ?, estado = ? WHERE numero = ?";
		try (Connection con = ConexionDB.conectar();
				PreparedStatement psHistorial = con.prepareStatement(sqlHistorial);
				PreparedStatement ps = con.prepareStatement(sql)) {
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
				int filas = ps.executeUpdate();
				con.commit();
				return filas == 1;
			} catch (SQLException e) {
				con.rollback();
				throw e;
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al modificar la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public void guardarEstados(List<Habitacion> habitaciones) {
		String sql = "UPDATE habitacion SET estado = ? WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			for (Habitacion h : habitaciones) {
				ps.setString(1, h.getEstado().name());
				ps.setInt(2, h.getNumero());
				ps.addBatch();
			}
			ps.executeBatch();
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al guardar los estados", e);
		}
	}

	public boolean borrarHabitacion(Habitacion h) {
		String sql = "DELETE FROM habitacion WHERE numero = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getNumero());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al borrar la habitación " + h.getNumero(), e);
			return false;
		}
	}

	public int actualizarPrecioPorTipo(TipoHabitacion tipo, double precio) {
		String sqlHistorial = "INSERT INTO historial_tarifa (numero_habitacion, precio_anterior, precio_nuevo, fecha) "
				+ "SELECT numero, precio_noche, ?, ? FROM habitacion WHERE tipo = ? AND precio_noche <> ?";
		String sql = "UPDATE habitacion SET precio_noche = ? WHERE tipo = ?";
		try (Connection con = ConexionDB.conectar();
				PreparedStatement psHistorial = con.prepareStatement(sqlHistorial);
				PreparedStatement ps = con.prepareStatement(sql)) {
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
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al cambiar las tarifas", e);
			return 0;
		}
	}

	public List<Object[]> cargarHistorialTarifas(Habitacion h) {
		List<Object[]> filas = new ArrayList<>();
		String sql = "SELECT fecha, precio_anterior, precio_nuevo FROM historial_tarifa WHERE numero_habitacion = ? ORDER BY id DESC";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getNumero());
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					filas.add(new Object[] { rs.getString("fecha"), rs.getDouble("precio_anterior"), rs.getDouble("precio_nuevo") });
				}
			}
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al cargar el historial de tarifas de la habitación " + h.getNumero(), e);
		}
		return filas;
	}

	public boolean insertarIncidencia(IncidenciasHabitacion inc) {
		String sql = "INSERT INTO incidencia (id, numero_habitacion, descripcion, fecha_apertura, resuelta, fecha_resolucion) VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, inc.getIdIncidencia());
			ps.setInt(2, inc.getHabitacion().getNumero());
			ps.setString(3, inc.getDescripcion());
			ps.setString(4, inc.getFechaApertura().toString());
			ps.setInt(5, inc.isResuelta() ? 1 : 0);
			ps.setString(6, inc.getFechaResolucion() == null ? null : inc.getFechaResolucion().toString());
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al insertar la incidencia " + inc.getIdIncidencia(), e);
			return false;
		}
	}

	public boolean resolverIncidencia(IncidenciasHabitacion inc) {
		String sql = "UPDATE incidencia SET resuelta = 1, fecha_resolucion = ? WHERE id = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			LocalDate fecha = inc.getFechaResolucion() == null ? LocalDate.now() : inc.getFechaResolucion();
			ps.setString(1, fecha.toString());
			ps.setInt(2, inc.getIdIncidencia());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al resolver la incidencia " + inc.getIdIncidencia(), e);
			return false;
		}
	}

	public boolean modificarIncidencia(IncidenciasHabitacion inc) {
		String sql = "UPDATE incidencia SET descripcion = ? WHERE id = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, inc.getDescripcion());
			ps.setInt(2, inc.getIdIncidencia());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al modificar la incidencia " + inc.getIdIncidencia(), e);
			return false;
		}
	}

	public boolean borrarIncidencia(IncidenciasHabitacion inc) {
		String sql = "DELETE FROM incidencia WHERE id = ?";
		try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, inc.getIdIncidencia());
			return ps.executeUpdate() == 1;
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "Error al borrar la incidencia " + inc.getIdIncidencia(), e);
			return false;
		}
	}
}