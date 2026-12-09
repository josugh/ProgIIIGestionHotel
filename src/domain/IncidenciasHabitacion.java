package domain;

import java.time.LocalDate;

public class IncidenciasHabitacion {

	private int idIncidencia;
	private Habitacion habitacion;
	private String descripcion;
	private LocalDate fechaApertura;
	private boolean resuelta;
	private LocalDate fechaResolucion;

	public IncidenciasHabitacion(Habitacion habitacion, String descripcion) {
		this(0, habitacion, descripcion, LocalDate.now(), false);
	}

	public IncidenciasHabitacion(int idIncidencia, Habitacion habitacion, String descripcion, LocalDate fechaApertura, boolean resuelta) {
		this.idIncidencia = idIncidencia;
		this.habitacion = habitacion;
		this.descripcion = descripcion;
		this.fechaApertura = fechaApertura;
		this.resuelta = resuelta;
	}

	public void abrir() {
		resuelta = false;
		fechaResolucion = null;
		habitacion.cambiarEstado(EstadoHabitacion.MANTENIMIENTO);
	}

	public void resolver() {
		resuelta = true;
		fechaResolucion = LocalDate.now();
		habitacion.cambiarEstado(EstadoHabitacion.DISPONIBLE);
	}

	public int getIdIncidencia() {
		return idIncidencia;
	}

	public void setIdIncidencia(int idIncidencia) {
		this.idIncidencia = idIncidencia;
	}

	public Habitacion getHabitacion() {
		return habitacion;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public LocalDate getFechaResolucion() {
		return fechaResolucion;
	}

	public void setFechaResolucion(LocalDate fechaResolucion) {
		this.fechaResolucion = fechaResolucion;
	}

	public LocalDate getFechaApertura() {
		return fechaApertura;
	}

	public boolean isResuelta() {
		return resuelta;
	}

	@Override
	public String toString() {
		if (!resuelta) {
			return fechaApertura + " - " + descripcion + " (pendiente)";
		}
		return fechaApertura + " - " + descripcion + (fechaResolucion == null ? " (resuelta)" : " (resuelta el " + fechaResolucion + ")");
	}
}