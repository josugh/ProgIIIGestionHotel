package gui;

import java.awt.Window;
import java.util.HashSet;
import java.util.Set;

import javax.swing.SwingUtilities;

import db.GestorBDHabitaciones;
import domain.EstadoHabitacion;
import domain.Habitacion;

public class HiloLimpieza extends Thread {

	public static final int SEGUNDOS_LIMPIEZA = 10;

	private static final Set<Integer> EN_LIMPIEZA = new HashSet<>();

	private Habitacion habitacion;

	private HiloLimpieza(Habitacion habitacion) {
		super("Limpieza-" + habitacion.getNumero());
		this.habitacion = habitacion;
		setDaemon(true);
	}

	public static boolean iniciar(Habitacion h) {
		synchronized (EN_LIMPIEZA) {
			if (EN_LIMPIEZA.contains(h.getNumero())) {
				return false;
			}
			EN_LIMPIEZA.add(h.getNumero());
		}
		h.cambiarEstado(EstadoHabitacion.LIMPIEZA);
		new GestorBDHabitaciones().guardarEstado(h);
		new HiloLimpieza(h).start();
		return true;
	}

	public static boolean estaEnLimpieza(Habitacion h) {
		synchronized (EN_LIMPIEZA) {
			return EN_LIMPIEZA.contains(h.getNumero());
		}
	}

	@Override
	public void run() {
		try {
			Thread.sleep(SEGUNDOS_LIMPIEZA * 1000L);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} finally {
			synchronized (EN_LIMPIEZA) {
				EN_LIMPIEZA.remove(habitacion.getNumero());
			}
		}
		SwingUtilities.invokeLater(() -> {
			if (habitacion.getEstado() == EstadoHabitacion.LIMPIEZA) {
				habitacion.cambiarEstado(EstadoHabitacion.DISPONIBLE);
				new GestorBDHabitaciones().guardarEstado(habitacion);
			}
			for (Window w : Window.getWindows()) {
				if (w instanceof PanelHabitaciones && w.isShowing()) {
					((PanelHabitaciones) w).actualizar();
				}
			}
		});
	}
}