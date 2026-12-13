package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import domain.Empleado;
import domain.EstadoHabitacion;
import domain.Hotel;
import domain.TipoEmpleado;

public class VentanaPrincipal extends JFrame implements Refrescable {

	private static final long serialVersionUID = 1L;
	private Hotel hotel;
	private Thread hiloResumen;
	private JLabel lblDisponibles = new JLabel("", SwingConstants.CENTER);
	private JLabel lblOcupadas = new JLabel("", SwingConstants.CENTER);
	private JLabel lblReservadas = new JLabel("", SwingConstants.CENTER);
	private JLabel lblOtras = new JLabel("", SwingConstants.CENTER);

	//Crear el menú principal con la cabecera, las tarjetas de resumen y los botones según los permisos
	@SuppressWarnings("unused")
	public VentanaPrincipal(Hotel hotel, Empleado empleado) {
		this.hotel = hotel;

		setTitle("Gestión Hotel - Menú principal");
		setSize(680, 520);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

		JPanel panelResumen = new JPanel(new GridLayout(1, 4, 12, 12));
		panelResumen.setBorder(BorderFactory.createEmptyBorder(16, 16, 4, 16));
		panelResumen.add(tarjeta(lblDisponibles, "Disponibles", Estilo.VERDE));
		panelResumen.add(tarjeta(lblOcupadas, "Ocupadas", Estilo.ROJO));
		panelResumen.add(tarjeta(lblReservadas, "Reservadas", Estilo.AMARILLO));
		panelResumen.add(tarjeta(lblOtras, "Limpieza / mant.", Estilo.AZUL));

		JPanel panelArriba = new JPanel(new BorderLayout());
		panelArriba.add(Estilo.cabecera("Gestión Hotel", "Bienvenido/a, " + empleado.getNombre() + " (" + empleado.getTipo() + ")"), BorderLayout.NORTH);
		panelArriba.add(panelResumen, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new GridLayout(0, 3, 12, 12));
		panelBotones.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		JButton btnHabitaciones = new JButton("Habitaciones");
		JButton btnClientes = new JButton("Clientes");
		JButton btnReservas = new JButton("Reservas");
		JButton btnCheckInOut = new JButton("Check-in / Check-out");
		JButton btnCalendario = new JButton("Calendario");
		JButton btnFacturacion = new JButton("Facturación");
		JButton btnServicios = new JButton("Servicios extra");
		JButton btnEmpleados = new JButton("Empleados");
		JButton btnCerrarSesion = new JButton("Cerrar sesión");
		panelBotones.add(btnHabitaciones);
		panelBotones.add(btnClientes);
		panelBotones.add(btnReservas);
		panelBotones.add(btnCheckInOut);
		panelBotones.add(btnCalendario);
		panelBotones.add(btnFacturacion);
		panelBotones.add(btnServicios);
		panelBotones.add(btnEmpleados);
		panelBotones.add(btnCerrarSesion);
		for (JButton b : new JButton[] { btnHabitaciones, btnClientes, btnReservas, btnCheckInOut, btnFacturacion, btnServicios, btnEmpleados }) {
			b.setFont(Estilo.fuente(Font.BOLD, 14));
		}
		btnCerrarSesion.setFont(Estilo.fuente(Font.PLAIN, 14));

		panelResumen.add(panelArriba, BorderLayout.NORTH);
		panelResumen.add(panelBotones, BorderLayout.CENTER);

		btnHabitaciones.addActionListener(e -> new PanelHabitaciones(hotel, empleado).setVisible(true));
		btnClientes.addActionListener(e -> new VentanaClientes(hotel.getClientes()).setVisible(true));
		btnReservas.addActionListener(e -> new VentanaReservas(hotel.getClientes(), hotel.getHabitaciones(), hotel.getReservas()).setVisible(true));
		btnCheckInOut.addActionListener(e -> new VentanaCheckInOut(hotel.getReservas()).setVisible(true));
		btnCalendario.addActionListener(e -> new VentanaCalendario(hotel).setVisible(true));
		btnFacturacion.addActionListener(e -> new VentanaFacturacion(hotel.getReservas()).setVisible(true));
		btnServicios.addActionListener(e -> new VentanaServiciosExtra(hotel.getReservas(), hotel.getServicios()).setVisible(true));
		btnEmpleados.addActionListener(e -> new VentanaEmpleados(hotel.getEmpleados(), empleado));
		btnEmpleados.setEnabled(empleado.tienePermiso(TipoEmpleado.GERENCIA));
		btnCerrarSesion.addActionListener(e -> cerrarSesion());

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});

		actualizarResumen();
		iniciarHiloResumen();
		setVisible(true);
	}

	//Actualizar las tarjetas cuando otra ventana cambia algo
	@Override
	public void refrescar() {
		actualizarResumen();
	}

	//Crear una tarjeta de color con un número grande y su texto debajo
	private JPanel tarjeta(JLabel lblValor, String texto, Color color) {
		lblValor.setFont(Estilo.fuente(Font.BOLD, 26));
		lblValor.setForeground(Estilo.AZUL_OSCURO);
		JLabel lblTexto = new JLabel(texto, SwingConstants.CENTER);
		lblTexto.setFont(Estilo.fuente(Font.PLAIN, 12));
		lblTexto.setForeground(Estilo.AZUL_OSCURO);
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(color);
		panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color.darker()), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
		panel.add(lblValor, BorderLayout.CENTER);
		panel.add(lblTexto, BorderLayout.SOUTH);
		return panel;
	}

	//Contar las habitaciones de cada estado y ponerlas en las tarjetas
	private void actualizarResumen() {
		int disponibles = hotel.contarHabitaciones(EstadoHabitacion.DISPONIBLE);
		int ocupadas = hotel.contarHabitaciones(EstadoHabitacion.OCUPADA);
		int reservadas = hotel.contarHabitaciones(EstadoHabitacion.RESERVADA);
		int otras = hotel.getHabitaciones().size() - disponibles - ocupadas - reservadas;
		lblDisponibles.setText(String.valueOf(disponibles));
		lblOcupadas.setText(String.valueOf(ocupadas));
		lblReservadas.setText(String.valueOf(reservadas));
		lblOtras.setText(String.valueOf(otras));
	}

	//Hilo que actualiza el resumen cada 2 segundos hasta que se cierra la sesión
	private void iniciarHiloResumen() {
		hiloResumen = new Thread(() -> {
			while (!Thread.currentThread().isInterrupted()) {
				try {
					Thread.sleep(2000);
				} catch (InterruptedException e) {
					return;
				}
				SwingUtilities.invokeLater(this::actualizarResumen);
			}
		});
		hiloResumen.setDaemon(true);
		hiloResumen.start();
	}

	//Cerrar todas las ventanas, parar el hilo y volver al login
	private void cerrarSesion() {
		int opcion = JOptionPane.showConfirmDialog(this, "¿Quieres cerrar sesión?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);
		if (opcion == JOptionPane.YES_OPTION) {
			hiloResumen.interrupt();
			for (Window w : Window.getWindows()) {
				if (w != this) {
					w.dispose();
				}
			}
			dispose();
			new VentanaLogin(hotel);
		}
	}

	//Preguntar antes de cerrar la aplicación
	private void salir() {
		int opcion = JOptionPane.showConfirmDialog(this, "¿Quieres salir de la aplicación?", "Salir", JOptionPane.YES_NO_OPTION);
		if (opcion == JOptionPane.YES_OPTION) {
			System.exit(0);
		}
	}
}