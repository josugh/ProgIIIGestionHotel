package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import domain.Habitacion;
import domain.Hotel;
import domain.IncidenciasHabitacion;
import domain.Reserva;

public class VentanaCalendario extends JFrame implements Refrescable {

	private static final long serialVersionUID = 1L;
	private static final int DIAS = 14;
	private static final String MANTENIMIENTO = "Mant.";
	private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("es-ES"));
	private static final DateTimeFormatter FORMATO_RANGO = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-ES"));
	private Hotel hotel;
	private LocalDate inicio = LocalDate.now();
	private DefaultTableModel modelo;
	private JTable tabla;
	private JLabel lblRango = new JLabel();

	//Crear la ventana con los botones de navegación, la tabla y la leyenda
	@SuppressWarnings("unused")
	public VentanaCalendario(Hotel hotel) {
		this.hotel = hotel;
		setTitle("Gestión Hotel - Calendario de ocupación");
		setSize(1180, 620);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JButton btnAnterior = new JButton("< Semana anterior");
		JButton btnHoy = new JButton("Hoy");
		JButton btnSiguiente = new JButton("Semana siguiente >");
		lblRango.setFont(Estilo.fuente(Font.BOLD, 14));
		lblRango.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

		JPanel panelArriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelArriba.add(btnAnterior);
		panelArriba.add(btnHoy);
		panelArriba.add(btnSiguiente);
		panelArriba.add(lblRango);

		JPanel panelLeyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
		panelLeyenda.add(leyenda("En curso", Estilo.ROJO));
		panelLeyenda.add(leyenda("Confirmada / pendiente", Estilo.AMARILLO));
		panelLeyenda.add(leyenda("Finalizada", Estilo.VERDE));
		panelLeyenda.add(leyenda("Mantenimiento", Estilo.GRIS));
		panelLeyenda.add(leyenda("Libre", Color.WHITE));

		modelo = new DefaultTableModel() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		tabla.setRowHeight(26);
		tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
		tabla.getTableHeader().setReorderingAllowed(false);
		tabla.setDefaultRenderer(Object.class, new RendererCalendario());

		add(panelArriba, BorderLayout.NORTH);
		add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(panelLeyenda, BorderLayout.SOUTH);

		btnAnterior.addActionListener(e -> mover(-7));
		btnSiguiente.addActionListener(e -> mover(7));
		btnHoy.addActionListener(e -> {
			inicio = LocalDate.now();
			cargar();
		});

		cargar();
		Estilo.decorar(this, "Calendario de ocupación", "Reservas de cada habitación en las próximas dos semanas");
	}

	//Volver a cargar el calendario cuando otra ventana cambia algo
	@Override
	public void refrescar() {
		cargar();
	}

	//Crear las columnas de los 14 días y una fila por habitación con su reserva o mantenimiento
	private void cargar() {
		Object[] columnas = new Object[DIAS + 1];
		columnas[0] = "Habitación";
		for (int i = 0; i < DIAS; i++) {
			LocalDate dia = inicio.plusDays(i);
			columnas[i + 1] = dia.equals(LocalDate.now()) ? "Hoy " + dia.format(DateTimeFormatter.ofPattern("dd/MM")) : FORMATO_DIA.format(dia);
		}
		modelo.setDataVector(new Object[0][], columnas);
		for (Habitacion h : hotel.getHabitaciones()) {
			Object[] fila = new Object[DIAS + 1];
			fila[0] = h.getNumero() + " · " + h.getTipo();
			boolean enMantenimiento = tieneIncidenciaPendiente(h);
			for (int i = 0; i < DIAS; i++) {
				LocalDate dia = inicio.plusDays(i);
				Reserva r = reservaDelDia(h, dia);
				if (r != null) {
					fila[i + 1] = r;
				} else if (enMantenimiento && !dia.isBefore(LocalDate.now())) {
					fila[i + 1] = MANTENIMIENTO;
				}
			}
			modelo.addRow(fila);
		}
		tabla.getColumnModel().getColumn(0).setPreferredWidth(130);
		for (int i = 1; i <= DIAS; i++) {
			tabla.getColumnModel().getColumn(i).setPreferredWidth(72);
		}
		lblRango.setText("Del " + FORMATO_RANGO.format(inicio) + " al " + FORMATO_RANGO.format(inicio.plusDays(DIAS - 1)));
	}

	//Avanzar o retroceder los días indicados
	private void mover(int dias) {
		inicio = inicio.plusDays(dias);
		cargar();
	}

	//Devolver la reserva no cancelada que ocupa la habitación ese día, o null
	private Reserva reservaDelDia(Habitacion h, LocalDate dia) {
		for (Reserva r : hotel.getReservas()) {
			if (r.getHabitacion() == h && !r.estaCancelada() && !dia.isBefore(r.getFechaEntrada()) && dia.isBefore(r.getFechaSalida())) {
				return r;
			}
		}
		return null;
	}

	//Comprobar si la habitación tiene alguna incidencia sin resolver
	private boolean tieneIncidenciaPendiente(Habitacion h) {
		for (IncidenciasHabitacion inc : hotel.getIncidencias()) {
			if (inc.getHabitacion() == h && !inc.isResuelta()) {
				return true;
			}
		}
		return false;
	}

	//Crear una etiqueta de color para la leyenda
	private JLabel leyenda(String texto, Color color) {
		JLabel lbl = new JLabel(texto);
		lbl.setOpaque(true);
		lbl.setBackground(color);
		lbl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color.darker()), BorderFactory.createEmptyBorder(3, 8, 3, 8)));
		return lbl;
	}

	private class RendererCalendario extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		//Mostrar el nombre del cliente y pintar la celda según el estado de la reserva
		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			Object texto = value;
			if (value instanceof Reserva) {
				texto = ((Reserva) value).getCliente().getNombre();
			}
			Component c = super.getTableCellRendererComponent(table, texto, isSelected, hasFocus, row, column);
			setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
			setToolTipText(null);
			if (isSelected) {
				return c;
			}
			if (value instanceof Reserva) {
				Reserva r = (Reserva) value;
				c.setBackground(Estilo.color(r.getEstadoReserva()));
				setToolTipText("Reserva " + r.getIdReserva() + " · " + r.getCliente().mostrarInformacion() + " · " + r.getFechaEntrada() + " a " + r.getFechaSalida() + " · " + r.getEstadoReserva());
			} else if (MANTENIMIENTO.equals(value)) {
				c.setBackground(Estilo.GRIS);
			} else if (column == 0) {
				c.setBackground(Estilo.FONDO);
				c.setFont(c.getFont().deriveFont(Font.BOLD));
			} else {
				c.setBackground(Color.WHITE);
			}
			return c;
		}
	}
}