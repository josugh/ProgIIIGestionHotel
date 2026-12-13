package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import db.ConsumoDAO;
import domain.ConsumoHabitacion;
import domain.EstadoReserva;
import domain.Reserva;
import domain.ServicioHabitacion;

public class VentanaServiciosExtra extends JFrame implements Refrescable {

	private static final long serialVersionUID = 1L;
	private List<Reserva> reservas;
	private List<ServicioHabitacion> servicios;
	private JComboBox<Reserva> cbReserva;
	private JComboBox<ServicioHabitacion> cbServicio;
	private JSpinner spCantidad;
	private JLabel lblPrecio;
	private JLabel lblTotal;
	private JTable tablaServicios;
	private DefaultTableModel modeloServicios;

	//Crear la ventana y cargar las reservas en curso
	public VentanaServiciosExtra(List<Reserva> reservas, List<ServicioHabitacion> servicios) {
		this.reservas = reservas;
		this.servicios = servicios;
		setTitle("Gestión Hotel - Servicios Extra");
		setSize(750, 450);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		crearVentana();
		cargarReservas();
	}

	//Volver a cargar las reservas sin perder la seleccionada
	@Override
	public void refrescar() {
		Object seleccionada = cbReserva.getSelectedItem();
		cargarReservas();
		if (seleccionada != null) {
			cbReserva.setSelectedItem(seleccionada);
		}
	}

	//Crear el selector de reserva, el panel para añadir servicios, la tabla y los botones
	@SuppressWarnings("unused")
	private void crearVentana() {
		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		setContentPane(panelPrincipal);

		JPanel panelSuperior = new JPanel(new GridLayout(2, 1));

		JPanel panelReserva = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelReserva.setBorder(BorderFactory.createTitledBorder("Datos de la reserva"));
		cbReserva = new JComboBox<>();
		panelReserva.add(new JLabel("Reserva:"));
		panelReserva.add(cbReserva);
		panelSuperior.add(panelReserva);

		JPanel panelAnadir = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelAnadir.setBorder(BorderFactory.createTitledBorder("Añadir servicio"));
		cbServicio = new JComboBox<>();
		for (ServicioHabitacion s : servicios) {
			cbServicio.addItem(s);
		}
		spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
		lblPrecio = new JLabel("0,00 €");
		JButton btnAnadir = new JButton("Añadir servicio");
		panelAnadir.add(new JLabel("Servicio:"));
		panelAnadir.add(cbServicio);
		panelAnadir.add(new JLabel("Cantidad:"));
		panelAnadir.add(spCantidad);
		panelAnadir.add(lblPrecio);
		panelAnadir.add(btnAnadir);
		panelSuperior.add(panelAnadir);

		panelPrincipal.add(panelSuperior, BorderLayout.NORTH);

		modeloServicios = new DefaultTableModel(new String[] { "Servicio", "Cantidad", "Precio unitario", "Subtotal" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tablaServicios = new JTable(modeloServicios);
		JScrollPane scroll = new JScrollPane(tablaServicios);
		scroll.setBorder(BorderFactory.createTitledBorder("Servicios consumidos"));
		panelPrincipal.add(scroll, BorderLayout.CENTER);

		JPanel panelInferior = new JPanel(new BorderLayout());
		lblTotal = new JLabel("Total servicios: 0,00 €");
		panelInferior.add(lblTotal, BorderLayout.NORTH);
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnEliminar = new JButton("Eliminar servicio");
		panelBotones.add(btnEliminar);
		panelInferior.add(panelBotones, BorderLayout.SOUTH);
		panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

		cbReserva.addActionListener(e -> mostrarConsumos());
		cbServicio.addActionListener(e -> actualizarPrecio());
		btnAnadir.addActionListener(e -> anadirServicio());
		btnEliminar.addActionListener(e -> eliminarServicio());

		actualizarPrecio();
	}

	//Cargar en el selector solo las reservas en curso
	private void cargarReservas() {
		cbReserva.removeAllItems();
		for (Reserva r : reservas) {
			if (r.getEstadoReserva() == EstadoReserva.EN_CURSO) {
				cbReserva.addItem(r);
			}
		}
		mostrarConsumos();
	}

	//Mostrar los consumos de la reserva seleccionada y su total
	private void mostrarConsumos() {
		modeloServicios.setRowCount(0);
		Reserva r = (Reserva) cbReserva.getSelectedItem();
		double total = 0;
		if (r != null) {
			for (ConsumoHabitacion c : r.getConsumos()) {
				modeloServicios.addRow(new Object[] { c.getServicio().getNombre(), c.getCantidad(), Estilo.euros(c.getServicio().getPrecio()), Estilo.euros(c.calcularSubtotal()) });
				total += c.calcularSubtotal();
			}
		}
		lblTotal.setText("Total servicios: " + Estilo.euros(total));
	}

	//Mostrar el precio del servicio seleccionado
	private void actualizarPrecio() {
		ServicioHabitacion servicio = (ServicioHabitacion) cbServicio.getSelectedItem();
		if (servicio != null) {
			lblPrecio.setText(Estilo.euros(servicio.getPrecio()));
		}
	}

	//Añadir un consumo a la reserva y guardarlo (el id lo genera la base de datos)
	private void anadirServicio() {
		Reserva r = (Reserva) cbReserva.getSelectedItem();
		ServicioHabitacion servicio = (ServicioHabitacion) cbServicio.getSelectedItem();
		if (r == null || servicio == null || r.getEstadoReserva() != EstadoReserva.EN_CURSO) {
			Estilo.aviso(this, "Selecciona una reserva en curso.");
			return;
		}
		int cantidad = (Integer) spCantidad.getValue();
		ConsumoHabitacion consumo = new ConsumoHabitacion(0, r, servicio, cantidad, LocalDate.now(), "");
		try {
			ConsumoDAO.insertarConsumo(consumo);
		} catch (SQLException e) {
			Estilo.error(this, "No se ha podido guardar el consumo: " + e.getMessage());
			return;
		}
		r.getConsumos().add(consumo);
		mostrarConsumos();
		spCantidad.setValue(1);
	}

	//Eliminar el consumo seleccionado de la reserva y de la base de datos
	private void eliminarServicio() {
		Reserva r = (Reserva) cbReserva.getSelectedItem();
		int fila = tablaServicios.getSelectedRow();
		if (r == null || fila == -1 || r.getEstadoReserva() != EstadoReserva.EN_CURSO) {
			Estilo.aviso(this, "Selecciona un consumo de una reserva en curso.");
			return;
		}
		ConsumoHabitacion consumo = r.getConsumos().get(fila);
		try {
			ConsumoDAO.eliminarConsumo(consumo.getIdConsumo());
		} catch (SQLException e) {
			Estilo.error(this, "No se ha podido eliminar el consumo: " + e.getMessage());
			return;
		}
		r.getConsumos().remove(fila);
		mostrarConsumos();
	}
}