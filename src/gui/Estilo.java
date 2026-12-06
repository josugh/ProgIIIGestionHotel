package gui;

import java.awt.Color;
import java.awt.Component;
import java.util.Locale;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import domain.EstadoHabitacion;
import domain.EstadoReserva;

public class Estilo {

	public static final Color VERDE = new Color(200, 240, 200);
	public static final Color ROJO = new Color(250, 200, 200);
	public static final Color AMARILLO = new Color(255, 235, 180);
	public static final Color AZUL = new Color(200, 220, 250);
	public static final Color GRIS = new Color(215, 215, 215);

	private static final Locale ES = Locale.forLanguageTag("es-ES");

	public static Color color(EstadoHabitacion estado) {
		switch (estado) {
		case DISPONIBLE:
			return VERDE;
		case OCUPADA:
			return ROJO;
		case RESERVADA:
			return AMARILLO;
		case LIMPIEZA:
			return AZUL;
		default:
			return GRIS;
		}
	}

	public static Color color(EstadoReserva estado) {
		switch (estado) {
		case PENDIENTE:
		case CONFIRMADA:
			return AMARILLO;
		case EN_CURSO:
			return ROJO;
		case FINALIZADA:
			return VERDE;
		default:
			return GRIS;
		}
	}

	public static String euros(double cantidad) {
		return String.format(ES, "%.2f €", cantidad);
	}

	public static void error(Component padre, String mensaje) {
		JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
	}

	public static void aviso(Component padre, String mensaje) {
		JOptionPane.showMessageDialog(padre, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
	}

	public static void info(Component padre, String mensaje) {
		JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
	}

	public static boolean confirmar(Component padre, String mensaje) {
		return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}

	public static class RendererEstado extends DefaultTableCellRenderer {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setHorizontalAlignment(SwingConstants.CENTER);
			if (!isSelected) {
				if (value instanceof EstadoHabitacion) {
					c.setBackground(color((EstadoHabitacion) value));
				} else if (value instanceof EstadoReserva) {
					c.setBackground(color((EstadoReserva) value));
				} else if ("Pagada".equals(value)) {
					c.setBackground(VERDE);
				} else if ("Pendiente de pago".equals(value)) {
					c.setBackground(AMARILLO);
				} else {
					c.setBackground(table.getBackground());
				}
			}
			return c;
		}
	}
}