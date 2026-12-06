package domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BusquedaRecursivaHabitaciones {

	public static Habitacion buscarPorNumero(List<Habitacion> habitaciones, int numero) {
		List<Habitacion> ordenadas = new ArrayList<>(habitaciones);
		ordenadas.sort(Comparator.comparingInt(Habitacion::getNumero));
		return buscar(ordenadas, numero, 0, ordenadas.size() - 1);
	}

	private static Habitacion buscar(List<Habitacion> lista, int numero, int inicio, int fin) {
		if (inicio > fin) {
			return null;
		}
		int medio = (inicio + fin) / 2;
		int actual = lista.get(medio).getNumero();
		if (actual == numero) {
			return lista.get(medio);
		}
		if (numero < actual) {
			return buscar(lista, numero, inicio, medio - 1);
		}
		return buscar(lista, numero, medio + 1, fin);
	}
}