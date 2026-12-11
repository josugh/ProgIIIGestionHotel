package gui;

import java.awt.Window;

public interface Refrescable {

	void refrescar();

	static void refrescarVentanas(Window origen) {
		for (Window w : Window.getWindows()) {
			if (w != origen && w.isShowing() && w instanceof Refrescable) {
				((Refrescable) w).refrescar();
			}
		}
	}
}