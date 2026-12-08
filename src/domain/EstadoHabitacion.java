package domain;

public enum EstadoHabitacion {
	DISPONIBLE("Disponible"), OCUPADA("Ocupada"), RESERVADA("Reservada"), LIMPIEZA("Limpieza"), MANTENIMIENTO("Mantenimiento");

	private final String texto;

	EstadoHabitacion(String texto) {
		this.texto = texto;
	}

	@Override
	public String toString() {
		return texto;
	}
}