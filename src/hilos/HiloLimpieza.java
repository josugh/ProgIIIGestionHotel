package hilos;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingUtilities;

import db.HabitacionesDAO;
import domain.Configuracion;
import domain.EstadoHabitacion;
import domain.Habitacion;
import domain.Reserva;
import gui.Refrescable;

public class HiloLimpieza extends Thread {

	private static final Logger LOGGER = Logger.getLogger(HiloLimpieza.class.getName());
	public static final int SEGUNDOS_LIMPIEZA = Configuracion.segundosLimpieza();
	private static final Map<Integer, Integer> EN_LIMPIEZA = new HashMap<>();
	private Habitacion habitacion;
	private List<Reserva> reservas;

	//Crear el hilo de limpieza (daemon para que no impida cerrar la aplicación)
	private HiloLimpieza(Habitacion habitacion, List<Reserva> reservas) {
		super("Limpieza-" + habitacion.getNumero());
		this.habitacion = habitacion;
		this.reservas = reservas;
		setDaemon(true);
	}

	//Iniciar la limpieza sin tener en cuenta las reservas
	public static boolean iniciar(Habitacion h) {
		return iniciar(h, null);
	}

	//Iniciar la limpieza de una habitación; devuelve false si ya se estaba limpiando
	public static boolean iniciar(Habitacion h, List<Reserva> reservas) {
		synchronized (EN_LIMPIEZA) {
			if (EN_LIMPIEZA.containsKey(h.getNumero())) {
				return false;
			}
			EN_LIMPIEZA.put(h.getNumero(), SEGUNDOS_LIMPIEZA);
		}
		h.cambiarEstado(EstadoHabitacion.LIMPIEZA);
		guardarEstado(h);
		new HiloLimpieza(h, reservas).start();
		actualizarVentanas();
		return true;
	}

	//Comprobar si una habitación se está limpiando
	public static boolean estaEnLimpieza(Habitacion h) {
		synchronized (EN_LIMPIEZA) {
			return EN_LIMPIEZA.containsKey(h.getNumero());
		}
	}

	//Segundos que le quedan a la limpieza de una habitación
	public static int segundosRestantes(Habitacion h) {
		synchronized (EN_LIMPIEZA) {
			Integer segundos = EN_LIMPIEZA.get(h.getNumero());
			return segundos == null ? 0 : segundos;
		}
	}

	//Cuenta atrás de la limpieza y cambio de estado al terminar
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
				guardarEstado(habitacion);
			}
			actualizarVentanas();
		});
	}

	//Reservada si la habitación tiene una reserva pendiente o confirmada, si no DISPONIBLE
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

	//Guardar el estado en la base de datos
	private static void guardarEstado(Habitacion h) {
		try {
			HabitacionesDAO.guardarEstado(h);
		} catch (SQLException e) {
			LOGGER.log(Level.SEVERE, "No se ha podido guardar el estado de la habitación " + h.getNumero(), e);
		}
	}

	//Refrescar todas las ventanas abiertas
	private static void actualizarVentanas() {
		Refrescable.refrescarVentanas(null);
	}
}