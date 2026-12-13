package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

public class Tema {

	// COLORES GENERADOR POR LA IA 
	public static final Color PRIMARIO = new Color(109, 31, 47);      // burdeos #6D1F2F
	public static final Color ACENTO = new Color(201, 162, 39);       // dorado #C9A227
	public static final Color PELIGRO = new Color(74, 74, 74);        // gris oscuro #4A4A4A (cerrar sesión)
	public static final Color SECUNDARIO = new Color(140, 125, 120);  // gris cálido para botones secundarios
	public static final Color FONDO = new Color(247, 243, 240);         // marfil #F7F3F0
	public static final Color BORDE = new Color(228, 218, 212);
	public static final Color FILA_ALTERNA = new Color(251, 248, 246);
	public static final Color SELECCION = new Color(240, 220, 224);     // rosa muy suave (burdeos claro)
	public static final Color TEXTO = new Color(45, 38, 38);
	public static final Color TEXTO_SUAVE = new Color(120, 108, 105);

	// FUENTES GENERADAS POR LA IA
	public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 22);
	public static final Font SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
	public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
	public static final Font NEGRITA = new Font("Segoe UI", Font.BOLD, 14);
	public static final Font NUMERO = new Font("Segoe UI", Font.BOLD, 28);

	// Banda de color de arriba con título y subtítulo
	public static JPanel cabecera(String titulo, String subtitulo) {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(PRIMARIO);
		panel.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(TITULO);
		lblTitulo.setForeground(Color.WHITE);
		panel.add(lblTitulo, BorderLayout.NORTH);

		if (subtitulo != null) {
			JLabel lblSubtitulo = new JLabel(subtitulo);
			lblSubtitulo.setFont(SUBTITULO);
			lblSubtitulo.setForeground(new Color(232, 205, 160));
			panel.add(lblSubtitulo, BorderLayout.SOUTH);
		}
		return panel;
	}

	// Botón plano de un color
	// se oscurece al pasar el ratón
	public static JButton boton(String texto, Color fondo) {
		JButton boton = new JButton(texto);
		boton.setFont(NEGRITA);
		boton.setForeground(Color.WHITE);
		boton.setBackground(fondo);
		boton.setOpaque(true);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
		boton.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
		boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		Color hover = fondo.darker();
		boton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (boton.isEnabled()) {
					boton.setBackground(hover);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				boton.setBackground(fondo);
			}
		});
		return boton;
	}

	public static JButton botonContorno(String texto, Color color) {
		JButton boton = new JButton(texto);
		boton.setFont(SUBTITULO);
		boton.setForeground(color);
		boton.setBackground(Color.WHITE);
		boton.setOpaque(true);
		boton.setFocusPainted(false);
		boton.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(color, 1),
				BorderFactory.createEmptyBorder(6, 16, 6, 16)));
		boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		boton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				boton.setBackground(color);
				boton.setForeground(Color.WHITE);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				boton.setBackground(Color.WHITE);
				boton.setForeground(color);
			}
		});
		return boton;
	}

	// Panel blanco con borde fino: sirve de "tarjeta" para formularios y resúmenes
	public static JPanel tarjeta() {
		JPanel panel = new JPanel();
		panel.setBackground(Color.WHITE);
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE),
				BorderFactory.createEmptyBorder(14, 16, 14, 16)));
		return panel;
	}

	// Etiqueta de formulario
	public static JLabel etiqueta(String texto) {
		JLabel label = new JLabel(texto);
		label.setFont(NEGRITA);
		label.setForeground(TEXTO);
		return label;
	}

	// Campos de texto con borde fino y algo de margen interior
	public static void estilizarCampo(JComponent campo) {
		campo.setFont(NORMAL);
		campo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE),
				BorderFactory.createEmptyBorder(6, 8, 6, 8)));
	}

	// Tabla cabecera burdeos, filas alternas y color de selección suave
	public static void estilizarTabla(JTable tabla, JScrollPane scroll) {
		tabla.setFont(NORMAL);
		tabla.setRowHeight(30);
		tabla.setShowVerticalLines(false);
		tabla.setGridColor(BORDE);
		tabla.setSelectionBackground(SELECCION);
		tabla.setSelectionForeground(TEXTO);
		tabla.getTableHeader().setReorderingAllowed(false);

		DefaultTableCellRenderer cabecera = new DefaultTableCellRenderer();
		cabecera.setBackground(PRIMARIO);
		cabecera.setForeground(Color.WHITE);
		cabecera.setFont(NEGRITA);
		cabecera.setHorizontalAlignment(SwingConstants.CENTER);
		cabecera.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
		tabla.getTableHeader().setDefaultRenderer(cabecera);
		tabla.getTableHeader().setPreferredSize(new Dimension(0, 34)); 
		
		tabla.setDefaultRenderer(Object.class, new RendererFilas());

		scroll.getViewport().setBackground(Color.WHITE);
		scroll.setBorder(BorderFactory.createLineBorder(BORDE));
	}

	
	// en caso de que la imagen no exista ->  devuelve null y la ventana se abre igual, sin logo
	public static ImageIcon logo(String archivo, int ancho) {
		File f = new File("resources/img/" + archivo);
		if (!f.exists()) {
			return null;
		}
		ImageIcon icono = new ImageIcon(f.getPath());
		int alto = icono.getIconHeight() * ancho / icono.getIconWidth();
		Image img = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
		return new ImageIcon(img);
	}
	
	//Icono de la ventana

	public static void ponerIcono(JFrame ventana) {
		File f = new File("resources/img/pacha_icono.png");
		if (f.exists()) {
			ventana.setIconImage(new ImageIcon(f.getPath()).getImage());
		}
	}

	// Renderer de filas alternas 
	public static class RendererFilas extends DefaultTableCellRenderer {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
			setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
			if (!isSelected) {
				c.setBackground(row % 2 == 0 ? Color.WHITE : FILA_ALTERNA);
				c.setForeground(TEXTO);
			}
			return c;
		}
	}
	
	
	// GRAN PARTE ASISTIDA POR LA IA 
}