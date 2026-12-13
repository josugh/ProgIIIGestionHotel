package domain;

public class ServicioHabitacion {

	private int idServicio;
	private String nombre;
	private double precio;

	//Crear un servicio con su id, nombre y precio
	public ServicioHabitacion(int idServicio, String nombre, double precio) {
		this.idServicio = idServicio;
		this.nombre = nombre;
		this.precio = precio;
	}

	public int getIdServicio() {
		return idServicio;
	}

	public void setIdServicio(int idServicio) {
		this.idServicio = idServicio;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public double getPrecio() {
		return precio;
	}

	public void setPrecio(double precio) {
		this.precio = precio;
	}

	//Nombre y precio del servicio para mostrarlo en el desplegable
	@Override
	public String toString() {
		return nombre + " (" + precio + " €)";
	}
}