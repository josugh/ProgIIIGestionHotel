package domain;

public enum EstadoReserva {
	PENDIENTE("Pendiente"), CONFIRMADA("Confirmada"), EN_CURSO("En curso"), FINALIZADA("Finalizada"), CANCELADA("Cancelada");

	private final String texto;

	EstadoReserva(String texto) {
		this.texto = texto;
	}

	public boolean esModificable() {
		return this == PENDIENTE || this == CONFIRMADA;
	}

	@Override
	public String toString() {
		return texto;
	}
}