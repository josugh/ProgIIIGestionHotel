package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.*;

import domain.Empleado;
import domain.EstadoHabitacion;
import domain.Hotel;
import domain.TipoEmpleado;

public class VentanaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	private Hotel hotel;
	private JLabel lblDisponibles = new JLabel("", SwingConstants.CENTER);
	private JLabel lblOcupadas = new JLabel("", SwingConstants.CENTER);
	private JLabel lblReservadas = new JLabel("", SwingConstants.CENTER);
	private JLabel lblOtras = new JLabel("", SwingConstants.CENTER);
	private Thread hiloResumen;

	public VentanaPrincipal(Hotel hotel, Empleado empleado) {
		this.hotel = hotel;

		setTitle("Gestión Hotel - Menú principal");
		setSize(680, 470); 
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		getContentPane().setBackground(Tema.FONDO); 
		Tema.ponerIcono(this); // cerezas como icono de la ventana

		JLabel lblBienvenida = new JLabel("Bienvenido/a, " + empleado.getNombre() + " (" + empleado.getTipo() + ")", SwingConstants.CENTER);
		lblBienvenida.setFont(Tema.TITULO);
		lblBienvenida.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 0)); 
		lblBienvenida.setOpaque(true); 
		lblBienvenida.setBackground(Tema.PRIMARIO); 
		lblBienvenida.setForeground(Color.WHITE); 
		lblBienvenida.setIcon(Tema.logo("pacha_logo_blanco.png", 110)); // LOGO a la izquierda del texto
		lblBienvenida.setIconTextGap(20);

		JPanel panelResumen = new JPanel(new GridLayout(1, 4, 10, 10));
		panelResumen.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15), BorderFactory.createTitledBorder("Resumen de habitaciones"))); // TEMA: margen a los lados
		panelResumen.setOpaque(false); 
		panelResumen.add(lblDisponibles);
		panelResumen.add(lblOcupadas);
		panelResumen.add(lblReservadas);
		panelResumen.add(lblOtras);
		estilizarTarjeta(lblDisponibles, Estilo.VERDE); 
		estilizarTarjeta(lblOcupadas, Estilo.ROJO);
		estilizarTarjeta(lblReservadas, Estilo.AMARILLO);
		estilizarTarjeta(lblOtras, Estilo.AZUL);
		JPanel panelArriba = new JPanel(new BorderLayout());
		panelArriba.setOpaque(false); 
		panelArriba.add(lblBienvenida, BorderLayout.NORTH);
		panelArriba.add(panelResumen, BorderLayout.CENTER);
		JPanel panelBotones = new JPanel(new GridLayout(0, 3, 10, 10));
		
		panelBotones.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
		panelBotones.setOpaque(false); 
		
		//usamos TEMA en todos los botones
		JButton btnHabitaciones = Tema.boton("Habitaciones", Tema.PRIMARIO); 
		JButton btnClientes = Tema.boton("Clientes", Tema.PRIMARIO); 
		JButton btnReservas = Tema.boton("Reservas", Tema.PRIMARIO); 
		JButton btnCheckInOut = Tema.boton("Check-in / Check-out", Tema.PRIMARIO); 
		JButton btnFacturacion = Tema.boton("Facturación", Tema.PRIMARIO);
		JButton btnCerrarSesion = Tema.botonContorno("Cerrar sesión", Tema.PRIMARIO); 
		panelBotones.add(btnHabitaciones);
		panelBotones.add(btnClientes);
		panelBotones.add(btnReservas);
		panelBotones.add(btnCheckInOut);
		panelBotones.add(btnFacturacion);

		// BOTÓN EMPLEADOS solo lo ve gerencia 
		if (empleado.tienePermiso(TipoEmpleado.GERENCIA)) {
			JButton btnEmpleados = Tema.boton("Empleados", Tema.ACENTO); 
			panelBotones.add(btnEmpleados);
			btnEmpleados.addActionListener(e -> new VentanaEmpleados(hotel.getEmpleados(), empleado));
		}

		add(panelArriba, BorderLayout.NORTH);
		add(panelBotones, BorderLayout.CENTER);

		JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
		panelSur.setOpaque(false);
		panelSur.add(btnCerrarSesion);
		add(panelSur, BorderLayout.SOUTH);

		btnHabitaciones.addActionListener(e -> new PanelHabitaciones(hotel, empleado).setVisible(true));
		btnClientes.addActionListener(e -> new VentanaClientes(hotel.getClientes()).setVisible(true));
		btnReservas.addActionListener(e -> new VentanaReservas(hotel.getClientes(), hotel.getHabitaciones(), hotel.getReservas()).setVisible(true));
		btnCheckInOut.addActionListener(e -> new VentanaCheckInOut(hotel.getReservas()).setVisible(true));
		btnFacturacion.addActionListener(e -> new VentanaFacturacion().setVisible(true));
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

	// convierte un label del resumen en una tarjeta
	private void estilizarTarjeta(JLabel label, Color color) {
		label.setOpaque(true);
		label.setBackground(color);
		label.setForeground(Tema.TEXTO);
		label.setFont(Tema.NORMAL);
		label.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(color.darker()),
				BorderFactory.createEmptyBorder(8, 4, 8, 4)));
	}

	private void actualizarResumen() {
		int disponibles = hotel.contarHabitaciones(EstadoHabitacion.DISPONIBLE);
		int ocupadas = hotel.contarHabitaciones(EstadoHabitacion.OCUPADA);
		int reservadas = hotel.contarHabitaciones(EstadoHabitacion.RESERVADA);
		int otras = hotel.getHabitaciones().size() - disponibles - ocupadas - reservadas;
		lblDisponibles.setText("<html><center>Disponibles<br><font size='6'><b>" + disponibles + "</b></font></center></html>"); // TEMA: número grande
		lblOcupadas.setText("<html><center>Ocupadas<br><font size='6'><b>" + ocupadas + "</b></font></center></html>"); // TEMA: número grande
		lblReservadas.setText("<html><center>Reservadas<br><font size='6'><b>" + reservadas + "</b></font></center></html>"); // TEMA: número grande
		lblOtras.setText("<html><center>Limpieza / mant.<br><font size='6'><b>" + otras + "</b></font></center></html>"); // TEMA: número grande
	}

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

	private void salir() {
		int opcion = JOptionPane.showConfirmDialog(this, "¿Quieres salir de la aplicación?", "Salir", JOptionPane.YES_NO_OPTION);
		if (opcion == JOptionPane.YES_OPTION) {
			System.exit(0);
		}
	}
	
	
	//HE SIDO ASISTIDO CON LA IA PARA SER MAS EFICIENTE Y DEJAR VISUALMENTE MEJOR ESTE VENTANA A LA HORA DE IMPLEMENTAR LA CLASE TEMA ( UNAI)
}