package domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BusquedaHabitaciones {

	//Buscar una habitación por su número; ordena una copia de la lista y hace búsqueda binaria
	public static Habitacion buscarPorNumero(List<Habitacion> habitaciones, int numero) {
		List<Habitacion> ordenadas = new ArrayList<>(habitaciones);
		ordenadas.sort(Comparator.comparingInt(Habitacion::getNumero));
		return buscar(ordenadas, numero, 0, ordenadas.size() - 1);
	}

	//Búsqueda binaria recursiva: mira el elemento del medio y sigue por la mitad izquierda o derecha.
	//Caso base: el rango está vacío (no existe) o el del medio es el que se busca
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