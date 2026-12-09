package gui;

import java.awt.Window;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.SwingUtilities;

import db.GestorBDHabitaciones;
import domain.EstadoHabitacion;
import domain.Habitacion;
import domain.Reserva;

public class HiloLimpieza extends Thread {

	public static final int SEGUNDOS_LIMPIEZA = 10;

	private static final Map<Integer, Integer> EN_LIMPIEZA = new HashMap<>();

	private Habitacion habitacion;
	private List<Reserva> reservas;

	private HiloLimpieza(Habitacion habitacion, List<Reserva> reservas) {
		super("Limpieza-" + habitacion.getNumero());
		this.habitacion = habitacion;
		this.reservas = reservas;
		setDaemon(true);
	}

	public static boolean iniciar(Habitacion h) {
		return iniciar(h, null);
	}

	public static boolean iniciar(Habitacion h, List<Reserva> reservas) {
		synchronized (EN_LIMPIEZA) {
			if (EN_LIMPIEZA.containsKey(h.getNumero())) {
				return false;
			}
			EN_LIMPIEZA.put(h.getNumero(), SEGUNDOS_LIMPIEZA);
		}
		h.cambiarEstado(EstadoHabitacion.LIMPIEZA);
		new GestorBDHabitaciones().guardarEstado(h);
		new HiloLimpieza(h, reservas).start();
		actualizarVentanas();
		return true;
	}

	public static boolean estaEnLimpieza(Habitacion h) {
		synchronized (EN_LIMPIEZA) {
			return EN_LIMPIEZA.containsKey(h.getNumero());
		}
	}

	public static int segundosRestantes(Habitacion h) {
		synchronized (EN_LIMPIEZA) {
			Integer segundos = EN_LIMPIEZA.get(h.getNumero());
			return segundos == null ? 0 : segundos;
		}
	}

	@Override
	public void run() {
		try {
			for (int restantes = SEGUNDOS_LIMPIEZA - 1; restantes >= 0; restantes--) {
				Thread.sleep(1000);
				if (habitacion.getEstado() != EstadoHabitacion.LIMPIEZA) {
					break;
				}
				synchronized (EN_LIMPIEZA) {
					EN_LIMPIEZA.put(habitacion.getNumero(), restantes);
				}
				SwingUtilities.invokeLater(HiloLimpieza::actualizarVentanas);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} finally {
			synchronized (EN_LIMPIEZA) {
				EN_LIMPIEZA.remove(habitacion.getNumero());
			}
		}
		SwingUtilities.invokeLater(() -> {
			if (habitacion.getEstado() == EstadoHabitacion.LIMPIEZA) {
				habitacion.cambiarEstado(estadoTrasLimpieza());
				new GestorBDHabitaciones().guardarEstado(habitacion);
			}
			actualizarVentanas();
		});
	}

	private EstadoHabitacion estadoTrasLimpieza() {
		if (reservas != null) {
			for (Reserva r : reservas) {
				if (r.getHabitacion() == habitacion && r.getEstadoReserva().esModificable()) {
					return EstadoHabitacion.RESERVADA;
				}
			}
		}
		return EstadoHabitacion.DISPONIBLE;
	}

	private static void actualizarVentanas() {
		for (Window w : Window.getWindows()) {
			if (w instanceof PanelHabitaciones && w.isShowing()) {
				((PanelHabitaciones) w).actualizar();
			}
		}
	}
}