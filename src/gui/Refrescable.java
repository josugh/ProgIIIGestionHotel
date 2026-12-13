package gui;

import java.awt.Window;

public interface Refrescable {

	//Volver a cargar los datos de la ventana
	public void refrescar();

	//Refrescar todas las ventanas abiertas menos la que ha hecho el cambio
	public static void refrescarVentanas(Window origen) {
		for (Window w : Window.getWindows()) {
			if (w != origen && w.isShowing() && w instanceof Refrescable) {
				((Refrescable) w).refrescar();
			}
		}
	}
}