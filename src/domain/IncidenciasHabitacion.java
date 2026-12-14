package domain;

import java.time.LocalDate;

public class IncidenciasHabitacion {

	private int idIncidencia;
	private Habitacion habitacion;
	private String descripcion;
	private LocalDate fechaApertura;
	private boolean resuelta;
	private LocalDate fechaResolucion;

	//Crear una incidencia nueva abierta hoy
	public IncidenciasHabitacion(Habitacion habitacion, String descripcion) {
		this(0, habitacion, descripcion, LocalDate.now(), false);
	}

	//Crear una incidencia con todos sus datos
	public IncidenciasHabitacion(int idIncidencia, Habitacion habitacion, String descripcion, LocalDate fechaApertura, boolean resuelta) {
		this.idIncidencia = idIncidencia;
		this.habitacion = habitacion;
		this.descripcion = descripcion;
		this.fechaApertura = fechaApertura;
		this.resuelta = resuelta;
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

	public LocalDate getFechaApertura() {
		return fechaApertura;
	}

	public boolean isResuelta() {
		return resuelta;
	}

	public LocalDate getFechaResolucion() {
		return fechaResolucion;
	}

	public void setFechaResolucion(LocalDate fechaResolucion) {
		this.fechaResolucion = fechaResolucion;
	}

	//Abrir la incidencia y poner la habitación en mantenimiento
	public void abrir() {
		resuelta = false;
		fechaResolucion = null;
		habitacion.cambiarEstado(EstadoHabitacion.MANTENIMIENTO);
	}

	//Resolver la incidencia con la fecha de hoy y dejar la habitación disponible
	public void resolver() {
		resuelta = true;
		fechaResolucion = LocalDate.now();
		habitacion.cambiarEstado(EstadoHabitacion.DISPONIBLE);
	}

	//Fecha, descripción y si está pendiente o resuelta (con la fecha de resolución)
	@Override
	public String toString() {
		if (!resuelta) {
			return fechaApertura + " - " + descripcion + " (pendiente)";
		}
		return fechaApertura + " - " + descripcion + (fechaResolucion == null ? " (resuelta)" : " (resuelta el " + fechaResolucion + ")");
	}
}