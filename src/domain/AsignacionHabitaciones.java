package domain;

import java.util.ArrayList;
import java.util.List;

public class AsignacionHabitaciones {

	public static List<Habitacion> mejorAsignacion(List<Habitacion> libres, int personas) {
		return buscar(libres, 0, personas, new ArrayList<>(), null);
	}

	private static List<Habitacion> buscar(List<Habitacion> libres, int indice, int pendientes, List<Habitacion> actual, List<Habitacion> mejor) {
		if (pendientes <= 0) {
			if (mejor == null || esMejor(actual, mejor)) {
				return new ArrayList<>(actual);
			}
			return mejor;
		}
		if (indice == libres.size()) {
			return mejor;
		}
		if (mejor != null && precioNoche(actual) >= precioNoche(mejor)) {
			return mejor;
		}
		Habitacion h = libres.get(indice);
		actual.add(h);
		mejor = buscar(libres, indice + 1, pendientes - h.getTipo().getCapacidad(), actual, mejor);
		actual.remove(actual.size() - 1);
		return buscar(libres, indice + 1, pendientes, actual, mejor);
	}

	private static boolean esMejor(List<Habitacion> a, List<Habitacion> b) {
		double precioA = precioNoche(a);
		double precioB = precioNoche(b);
		if (precioA != precioB) {
			return precioA < precioB;
		}
		return a.size() < b.size();
	}

	public static double precioNoche(List<Habitacion> lista) {
		double total = 0;
		for (Habitacion h : lista) {
			total += h.getPrecioNoche();
		}
		return total;
	}

	public static int capacidad(List<Habitacion> lista) {
		int total = 0;
		for (Habitacion h : lista) {
			total += h.getTipo().getCapacidad();
		}
		return total;
	}
}