package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import domain.Empleado;
import domain.Hotel;

public class VentanaLogin extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final Font FUENTE_TEXTO = Estilo.fuente(Font.PLAIN, 14);
	
	private JTextField textoUsuario;
	private JPasswordField textoPassword;
	private JButton botonIniciarSesion;
	private JLabel labelEstado = new JLabel(" ", SwingConstants.CENTER);
	private Hotel hotel;

	public VentanaLogin(Hotel hotel) {
		this.hotel = hotel;
		setTitle("Gestión Hotel - Login");
		setSize(420, 320);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setResizable(false);

		//CABECERA
		add(Estilo.cabecera("Gestión Hotel", "Inicia sesión para continuar"), BorderLayout.NORTH);


		//PANEL LOGIN (para usuario y contraseña
		JPanel panelLogIn = new JPanel();
		panelLogIn.setLayout(new BoxLayout(panelLogIn, BoxLayout.Y_AXIS));
		panelLogIn.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));


		//PANEL LOGIN -> PANEL USUARIO
		JPanel panelUsuario = new JPanel(new FlowLayout(FlowLayout.CENTER));
		JLabel labelUsuario = new JLabel("Usuario:");
		labelUsuario.setFont(FUENTE_TEXTO);
		textoUsuario = new JTextField(15);

		panelUsuario.add(labelUsuario);
		panelUsuario.add(textoUsuario);
		panelLogIn.add(panelUsuario);


		//PANEL LOGIN -> PANEL CONTRASEÑA
		JPanel panelPassword = new JPanel(new FlowLayout(FlowLayout.CENTER));
		JLabel labelPassword = new JLabel("Contraseña:");
		labelPassword.setFont(FUENTE_TEXTO);
		textoPassword = new JPasswordField(15);

		panelPassword.add(labelPassword);
		panelPassword.add(textoPassword);
		panelLogIn.add(panelPassword);


		//PANEL LOGIN -> BOTON PARA INICIAR SESION
		JPanel panelBoton = new JPanel();
		botonIniciarSesion = new JButton("Iniciar sesión");
		Estilo.botonPrincipal(botonIniciarSesion);
		panelBoton.add(botonIniciarSesion);
		panelLogIn.add(panelBoton);

		//PANEL LOGIN -> MENSAJE DE ESTADO ("Comprobando...")
		labelEstado.setFont(FUENTE_TEXTO);
		labelEstado.setAlignmentX(CENTER_ALIGNMENT);
		panelLogIn.add(labelEstado);

		add(panelLogIn);

		botonIniciarSesion.addActionListener(e -> iniciarSesion());
		textoPassword.addActionListener(e -> iniciarSesion());


		setVisible(true);
	}

	private void iniciarSesion() {
		String usuario = textoUsuario.getText().trim();
		String password = new String(textoPassword.getPassword());
		if (usuario.isEmpty() || password.isEmpty()) {
			Estilo.error(this, "Introduce el usuario y la contraseña.");
			return;
		}

		activarFormulario(false);
		labelEstado.setText("Comprobando credenciales...");

		//la comprobación contra la BD fuera del hilo de Swing para que la ventana no se congele
		Thread hiloLogin = new Thread(() -> {
			Empleado empleado = hotel.iniciarSesion(usuario, password);

			SwingUtilities.invokeLater(() -> {
				if (empleado == null) {
					labelEstado.setText(" ");
					activarFormulario(true);
					Estilo.error(this, "Usuario o contraseña incorrectos.");
					textoPassword.setText("");
					textoPassword.requestFocus();
				} else {
					new VentanaPrincipal(hotel, empleado);
					dispose();
				}
			});
		});
		hiloLogin.setDaemon(true);   //IA
		hiloLogin.start();
	}

	private void activarFormulario(boolean activo) {
		textoUsuario.setEnabled(activo);
		textoPassword.setEnabled(activo);
		botonIniciarSesion.setEnabled(activo);
	}

}