package db;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import domain.EstadoHabitacion;
import domain.Habitacion;
import domain.IncidenciasHabitacion;
import domain.TipoHabitacion;

public class CargaCSV {

	private static final Logger LOGGER = Logger.getLogger(CargaCSV.class.getName());

	private static final String CARPETA_DATOS = "resources/data";

	//Funcion para cargar una habitacion
	public static void cargarHabitaciones(List<Habitacion> habitaciones) throws SQLException {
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
					if (buscar(habitaciones, numero) != null) {
						continue;
					}
					int planta = Integer.parseInt(campos[1].trim());
					TipoHabitacion tipo = TipoHabitacion.valueOf(campos[2].trim().toUpperCase());
					double precio = Double.parseDouble(campos[3].trim().replace(",", "."));
					Habitacion h = new Habitacion(numero, planta, tipo, precio, EstadoHabitacion.DISPONIBLE);
					HabitacionesDAO.insertarHabitacion(h);
					habitaciones.add(h);
				} catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
					LOGGER.warning("Línea incorrecta en habitaciones.csv: " + linea);
				}
			}
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "No se ha podido leer habitaciones.csv", e);
		}
	}

	//Funcion para cargar una incidencia
	public static void cargarIncidencias(List<Habitacion> habitaciones, int primerId) throws SQLException {
		File fichero = new File(CARPETA_DATOS, "incidencias.csv");
		if (!fichero.exists()) {
			return;
		}
		int siguienteId = primerId;
		try (BufferedReader br = new BufferedReader(new FileReader(fichero, StandardCharsets.UTF_8))) {
			br.readLine();
			String linea;
			while ((linea = br.readLine()) != null) {
				if (linea.isBlank()) {
					continue;
				}
				try {
					String[] campos = linea.split(";");
					Habitacion h = buscar(habitaciones, Integer.parseInt(campos[0].trim()));
					if (h == null) {
						LOGGER.warning("La habitación de esta incidencia no existe: " + linea);
						continue;
					}
					LocalDate fecha = LocalDate.parse(campos[2].trim());
					boolean resuelta = campos[3].trim().equalsIgnoreCase("si");
					IncidenciaDAO.insertarIncidencia(new IncidenciasHabitacion(siguienteId++, h, campos[1].trim(), fecha, resuelta));
				} catch (NumberFormatException | DateTimeParseException | ArrayIndexOutOfBoundsException e) {
					LOGGER.warning("Línea incorrecta en incidencias.csv: " + linea);
				}
			}
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "No se ha podido leer incidencias.csv", e);
		}
	}

	//Funcion auxiliar para buscar una habitacion por numero
	private static Habitacion buscar(List<Habitacion> habitaciones, int numero) {
		for (Habitacion h : habitaciones) {
			if (h.getNumero() == numero) {
				return h;
			}
		}
		return null;
	}
}