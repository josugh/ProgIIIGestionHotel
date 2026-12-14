package domain;

import java.util.ArrayList;
import java.util.List;

public class AsignacionHabitaciones {

	//Devolver la combinación de habitaciones libres más barata para el número de personas, o null si no hay ninguna
	public static List<Habitacion> mejorAsignacion(List<Habitacion> libres, int personas) {
		return buscar(libres, 0, personas, new ArrayList<>(), null);
	}

	//Sumar el precio por noche de una lista de habitaciones
	public static double precioNoche(List<Habitacion> lista) {
		double total = 0;
		for (Habitacion h : lista) {
			total += h.getPrecioNoche();
		}
		return total;
	}

	//Sumar la capacidad de una lista de habitaciones
	public static int capacidad(List<Habitacion> lista) {
		int total = 0;
		for (Habitacion h : lista) {
			total += h.getTipo().getCapacidad();
		}
		return total;
	}

	//Backtracking recursivo: en cada habitación se prueba cogerla y no cogerla.
	//Casos base: ya caben todas las personas o no quedan habitaciones.
	//Caso Recursivo: si la combinación actual ya cuesta lo mismo o más que la mejor, no se sigue por ahí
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

	//Una combinación es mejor si es más barata; si cuestan lo mismo, la que usa menos habitaciones
	private static boolean esMejor(List<Habitacion> a, List<Habitacion> b) {
		double precioA = precioNoche(a);
		double precioB = precioNoche(b);
		if (precioA != precioB) {
			return precioA < precioB;
		}
		return a.size() < b.size();
	}
}