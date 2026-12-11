package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;

import domain.EstadoHabitacion;
import domain.EstadoReserva;

public class Estilo {

	public static final Color VERDE = new Color(200, 240, 200);
	public static final Color ROJO = new Color(250, 200, 200);
	public static final Color AMARILLO = new Color(255, 235, 180);
	public static final Color AZUL = new Color(200, 220, 250);
	public static final Color GRIS = new Color(215, 215, 215);

	public static final Color AZUL_OSCURO = new Color(31, 58, 95);
	public static final Color ACENTO = new Color(47, 111, 176);
	public static final Color FONDO = new Color(243, 245, 248);
	public static final Color TEXTO_SUAVE = new Color(190, 205, 225);

	private static final String FUENTE = elegirFuente();

	private static final Locale ES = Locale.forLanguageTag("es-ES");

	private static String elegirFuente() {
		for (String nombre : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
			if (nombre.equals("Segoe UI")) {
				return nombre;
			}
		}
		return Font.SANS_SERIF;
	}

	public static Font fuente(int estilo, int tamano) {
		return new Font(FUENTE, estilo, tamano);
	}

	public static void aplicarTema() {
		try {
			for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
				if (info.getName().equals("Nimbus")) {
					UIManager.setLookAndFeel(info.getClassName());
					break;
				}
			}
		} catch (Exception e) {
			return;
		}
		UIManager.put("control", FONDO);
		UIManager.put("nimbusBlueGrey", new Color(196, 205, 218));
		UIManager.put("nimbusFocus", ACENTO);
		UIManager.put("nimbusSelectionBackground", ACENTO);
		UIManager.put("nimbusSelection", ACENTO);
		UIManager.put("defaultFont", fuente(Font.PLAIN, 13));
		UIManager.put("Table.alternateRowColor", new Color(247, 249, 252));
		UIManager.put("Table.gridColor", new Color(222, 227, 234));
		UIManager.put("Table.showGrid", true);
		UIManager.put("TitledBorder.font", fuente(Font.BOLD, 13));
	}

	public static JPanel cabecera(String titulo, String subtitulo) {
		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(fuente(Font.BOLD, 20));
		lblTitulo.setForeground(Color.WHITE);
		JLabel lblSubtitulo = new JLabel(subtitulo);
		lblSubtitulo.setFont(fuente(Font.PLAIN, 13));
		lblSubtitulo.setForeground(TEXTO_SUAVE);
		JPanel panel = new JPanel(new BorderLayout(0, 2));
		panel.setBackground(AZUL_OSCURO);
		panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
		panel.add(lblTitulo, BorderLayout.NORTH);
		panel.add(lblSubtitulo, BorderLayout.SOUTH);
		return panel;
	}

	public static void decorar(JFrame ventana, String titulo, String subtitulo) {
		Container contenido = ventana.getContentPane();
		JPanel nuevo = new JPanel(new BorderLayout());
		nuevo.add(cabecera(titulo, subtitulo), BorderLayout.NORTH);
		nuevo.add(contenido, BorderLayout.CENTER);
		ventana.setContentPane(nuevo);
		ventana.setSize(ventana.getWidth(), ventana.getHeight() + 64);
		ventana.setLocationRelativeTo(null);
	}

	public static void botonPrincipal(JButton boton) {
		boton.setBackground(ACENTO);
		boton.setForeground(Color.WHITE);
		boton.setFont(fuente(Font.BOLD, 13));
	}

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

	public static JSpinner selectorFecha(LocalDate fecha) {
		JSpinner selector = new JSpinner(new SpinnerDateModel());
		selector.setEditor(new JSpinner.DateEditor(selector, "yyyy-MM-dd"));
		ponerFecha(selector, fecha);
		return selector;
	}

	public static void ponerFecha(JSpinner selector, LocalDate fecha) {
		selector.setValue(Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()));
	}

	public static LocalDate leerFecha(JSpinner selector) {
		return ((Date) selector.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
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