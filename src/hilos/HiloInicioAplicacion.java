package hilos;

import java.util.logging.Logger;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import gui.VentanaLogin;

public class HiloInicioAplicacion extends Thread {

	private static final Logger LOGGER = Logger.getLogger(HiloInicioAplicacion.class.getName());
	private HiloCargaDatos hiloCarga;

	//Recibir el hilo de carga al que hay que esperar
	public HiloInicioAplicacion(HiloCargaDatos hiloCarga) {
		this.hiloCarga = hiloCarga;
	}

	//Esperar a que terminen de cargarse los datos y abrir el login
	@Override
	public void run() {
		try {
			LOGGER.info("Esperando a que se carguen los datos...");
			hiloCarga.join();
			if (hiloCarga.getError() != null) {
				SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, "Error al cargar el hotel: " + hiloCarga.getError().getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
				return;
			}
			LOGGER.info("Abriendo la aplicación...");
			SwingUtilities.invokeLater(() -> new VentanaLogin(hiloCarga.getHotel()));
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			LOGGER.warning("Inicio interrumpido");
		}
	}
}