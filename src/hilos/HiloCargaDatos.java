package hilos;

import java.util.logging.Level;
import java.util.logging.Logger;

import domain.Hotel;

public class HiloCargaDatos extends Thread {

	private static final Logger LOGGER = Logger.getLogger(HiloCargaDatos.class.getName());
	private Hotel hotel;
	private Exception error;

	//Devolver el hotel cargado
	public Hotel getHotel() {
		return hotel;
	}

	//Devolver el error si la carga ha fallado
	public Exception getError() {
		return error;
	}

	//Cargar todos los datos del hotel desde la base de datos
	@Override
	public void run() {
		try {
			LOGGER.info("Iniciando carga de datos...");
			hotel = new Hotel();
			LOGGER.info("Datos cargados correctamente");
		} catch (Exception e) {
			error = e;
			LOGGER.log(Level.SEVERE, "Error al cargar los datos", e);
		}
	}
}