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
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import db.FacturaDAO;
import db.HabitacionesDAO;
import db.ReservaDAO;
import domain.EstadoHabitacion;
import domain.EstadoReserva;
import domain.Factura;
import domain.Habitacion;
import domain.Reserva;

public class VentanaCheckInOut extends JFrame implements Refrescable {

	private static final long serialVersionUID = 1L;
	private List<Reserva> reservas;
	private JComboBox<Reserva> cbReservaEntrada;
	private JTextField txtClienteEntrada;
	private JTextField txtHabitacionEntrada;
	private JSpinner selFechaEntrada;
	private JSpinner spHuespedes;
	private JComboBox<Reserva> cbReservaSalida;
	private JTextField txtClienteSalida;
	private JTextField txtHabitacionSalida;
	private JSpinner selFechaSalida;

	//Crear la ventana con una pestaña para el check-in y otra para el check-out
	public VentanaCheckInOut(List<Reserva> reservas) {
		this.reservas = reservas;
		setTitle("Gestión Hotel - Check-in / Check-out");
		setSize(640, 330);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Check-in", crearPanelCheckIn());
		pestanas.addTab("Check-out", crearPanelCheckOut());
		add(pestanas);

		cargarReservas();
	}

	//Volver a cargar las reservas cuando otra ventana cambia algo
	@Override
	public void refrescar() {
		cargarReservas();
	}

	//Crear el formulario de la pestaña de check-in
	@SuppressWarnings("unused")
	private JPanel crearPanelCheckIn() {
		cbReservaEntrada = new JComboBox<>();
		txtClienteEntrada = new JTextField();
		txtHabitacionEntrada = new JTextField();
		selFechaEntrada = Estilo.selectorFecha(LocalDate.now());
		spHuespedes = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
		txtClienteEntrada.setEditable(false);
		txtHabitacionEntrada.setEditable(false);

		JPanel formulario = new JPanel(new GridLayout(5, 2, 5, 5));
		formulario.add(new JLabel("Reserva:"));
		formulario.add(cbReservaEntrada);
		formulario.add(new JLabel("Cliente:"));
		formulario.add(txtClienteEntrada);
		formulario.add(new JLabel("Habitación:"));
		formulario.add(txtHabitacionEntrada);
		formulario.add(new JLabel("Fecha entrada:"));
		formulario.add(selFechaEntrada);
		formulario.add(new JLabel("Huéspedes:"));
		formulario.add(spHuespedes);

		JButton btnConfirmar = new JButton("Confirmar check-in");
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelBotones.add(btnConfirmar);

		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		panel.add(formulario, BorderLayout.CENTER);
		panel.add(panelBotones, BorderLayout.SOUTH);

		cbReservaEntrada.addActionListener(e -> mostrarDatos(true));
		btnConfirmar.addActionListener(e -> confirmarCheckIn());
		return panel;
	}

	//Crear el formulario de la pestaña de check-out
	@SuppressWarnings("unused")
	private JPanel crearPanelCheckOut() {
		cbReservaSalida = new JComboBox<>();
		txtClienteSalida = new JTextField();
		txtHabitacionSalida = new JTextField();
		selFechaSalida = Estilo.selectorFecha(LocalDate.now());
		txtClienteSalida.setEditable(false);
		txtHabitacionSalida.setEditable(false);

		JPanel formulario = new JPanel(new GridLayout(4, 2, 5, 5));
		formulario.add(new JLabel("Reserva:"));
		formulario.add(cbReservaSalida);
		formulario.add(new JLabel("Cliente:"));
		formulario.add(txtClienteSalida);
		formulario.add(new JLabel("Habitación:"));
		formulario.add(txtHabitacionSalida);
		formulario.add(new JLabel("Fecha salida:"));
		formulario.add(selFechaSalida);

		JButton btnConfirmar = new JButton("Confirmar check-out");
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelBotones.add(btnConfirmar);

		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		panel.add(formulario, BorderLayout.CENTER);
		panel.add(panelBotones, BorderLayout.SOUTH);

		cbReservaSalida.addActionListener(e -> mostrarDatos(false));
		btnConfirmar.addActionListener(e -> confirmarCheckOut());
		return panel;
	}

	//Poner las reservas confirmadas en check-in y las que están en curso en check-out
	private void cargarReservas() {
		cbReservaEntrada.removeAllItems();
		cbReservaSalida.removeAllItems();
		for (Reserva r : reservas) {
			if (r.getEstadoReserva() == EstadoReserva.CONFIRMADA) {
				cbReservaEntrada.addItem(r);
			} else if (r.getEstadoReserva() == EstadoReserva.EN_CURSO) {
				cbReservaSalida.addItem(r);
			}
		}
		mostrarDatos(true);
		mostrarDatos(false);
	}

	//Rellenar los campos con los datos de la reserva seleccionada
	private void mostrarDatos(boolean entrada) {
		Reserva r = (Reserva) (entrada ? cbReservaEntrada : cbReservaSalida).getSelectedItem();
		String cliente = r == null ? "" : r.getCliente().mostrarInformacion();
		String habitacion = r == null ? "" : r.getHabitacion().toString();
		if (entrada) {
			txtClienteEntrada.setText(cliente);
			txtHabitacionEntrada.setText(habitacion);
			Estilo.ponerFecha(selFechaEntrada, r == null ? LocalDate.now() : r.getFechaEntrada());
			spHuespedes.setValue(r == null ? 1 : r.getNumeroHuespedes());
		} else {
			txtClienteSalida.setText(cliente);
			txtHabitacionSalida.setText(habitacion);
			Estilo.ponerFecha(selFechaSalida, r == null ? LocalDate.now() : r.getFechaSalida());
		}
	}

	//Hacer el check-in: la reserva pasa a EN_CURSO y la habitación a OCUPADA
	private void confirmarCheckIn() {
		Reserva r = (Reserva) cbReservaEntrada.getSelectedItem();
		if (r == null || r.getEstadoReserva() != EstadoReserva.CONFIRMADA) {
			Estilo.aviso(this, "Selecciona una reserva confirmada.");
			cargarReservas();
			return;
		}
		Habitacion h = r.getHabitacion();
		if (h.getEstado() != EstadoHabitacion.DISPONIBLE && h.getEstado() != EstadoHabitacion.RESERVADA) {
			Estilo.error(this, "La habitación " + h.getNumero() + " no está disponible.");
			return;
		}
		LocalDate fecha = Estilo.leerFecha(selFechaEntrada);
		if (!r.getFechaSalida().isAfter(fecha)) {
			Estilo.error(this, "La entrada tiene que ser anterior a la salida.");
			return;
		}
		int huespedes = (Integer) spHuespedes.getValue();
		if (huespedes > h.getTipo().getCapacidad()) {
			Estilo.error(this, "La habitación " + h.getNumero() + " es para " + h.getTipo().getCapacidad() + " personas como máximo.");
			return;
		}
		if (!fechasLibres(r, fecha, r.getFechaSalida())) {
			return;
		}
		LocalDate entradaAntes = r.getFechaEntrada();
		int huespedesAntes = r.getNumeroHuespedes();
		EstadoHabitacion estadoAntes = h.getEstado();
		r.modificarFechas(fecha, r.getFechaSalida());
		r.setNumeroHuespedes(huespedes);
		r.setEstadoReserva(EstadoReserva.EN_CURSO);
		h.cambiarEstado(EstadoHabitacion.OCUPADA);
		try {
			ReservaDAO.modificarReserva(r);
			HabitacionesDAO.guardarEstado(h);
		} catch (SQLException e) {
			r.modificarFechas(entradaAntes, r.getFechaSalida());
			r.setNumeroHuespedes(huespedesAntes);
			r.setEstadoReserva(EstadoReserva.CONFIRMADA);
			h.cambiarEstado(estadoAntes);
			Estilo.error(this, "No se ha podido guardar el check-in: " + e.getMessage());
			return;
		}
		Estilo.info(this, "Check-in hecho en la habitación " + h.getNumero() + ".");
		cargarReservas();
		Refrescable.refrescarVentanas(this);
	}

	//Hacer el check-out: finalizar la reserva, generar la factura y empezar la limpieza
	private void confirmarCheckOut() {
		Reserva r = (Reserva) cbReservaSalida.getSelectedItem();
		if (r == null || r.getEstadoReserva() != EstadoReserva.EN_CURSO) {
			Estilo.aviso(this, "Selecciona una reserva en curso.");
			cargarReservas();
			return;
		}
		LocalDate fecha = Estilo.leerFecha(selFechaSalida);
		if (!fecha.isAfter(r.getFechaEntrada())) {
			Estilo.error(this, "La salida tiene que ser posterior a la entrada.");
			return;
		}
		if (!fechasLibres(r, r.getFechaEntrada(), fecha)) {
			return;
		}
		Habitacion h = r.getHabitacion();
		LocalDate salidaAntes = r.getFechaSalida();
		r.modificarFechas(r.getFechaEntrada(), fecha);
		r.setEstadoReserva(EstadoReserva.FINALIZADA);
		Factura factura = r.generarFactura();
		try {
			ReservaDAO.modificarReserva(r);
			FacturaDAO.insertarFactura(factura);
		} catch (SQLException e) {
			r.modificarFechas(r.getFechaEntrada(), salidaAntes);
			r.setEstadoReserva(EstadoReserva.EN_CURSO);
			r.setFactura(null);
			Estilo.error(this, "No se ha podido guardar el check-out: " + e.getMessage());
			return;
		}
		PanelHabitaciones.iniciarLimpieza(h, reservas);
		Estilo.info(this, "Check-out hecho.\nNoches: " + r.calcularNoches() + "\nTotal factura: " + Estilo.euros(factura.getTotal()));
		cargarReservas();
		Refrescable.refrescarVentanas(this);
		new VentanaFacturacion(reservas).setVisible(true);
	}

	//Comprobar que las nuevas fechas no se solapan con otra reserva de la misma habitación
	private boolean fechasLibres(Reserva original, LocalDate entrada, LocalDate salida) {
		Reserva prueba = new Reserva(original.getIdReserva(), original.getCliente(), original.getHabitacion(), entrada, salida, original.getNumeroHuespedes());
		for (Reserva r : reservas) {
			if (r != original && r.getEstadoReserva() != EstadoReserva.FINALIZADA && prueba.seSolapaCon(r)) {
				Estilo.error(this, "Esas fechas coinciden con otra reserva de la habitación.");
				return false;
			}
		}
		return true;
	}
}