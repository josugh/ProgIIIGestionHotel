package domain;

public enum TipoHabitacion {
	INDIVIDUAL("Individual", 1), DOBLE("Doble", 2), TRIPLE("Triple", 3), SUITE("Suite", 4);

	private final String texto;
	private final int capacidad;

	TipoHabitacion(String texto, int capacidad) {
		this.texto = texto;
		this.capacidad = capacidad;
	}

	public int getCapacidad() {
		return capacidad;
	}

	@Override
	public String toString() {
		return texto;
	}
}