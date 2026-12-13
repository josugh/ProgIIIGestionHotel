package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import db.EmpleadoDAO;
import domain.Empleado;
import domain.TipoEmpleado;

public class VentanaEmpleados extends JFrame {

	private static final long serialVersionUID = 1L;
	private List<Empleado> empleados;
	private Empleado empleadoActual;
	private DefaultTableModel modeloTabla;
	private JTable tablaEmpleados;
	private JTextField textoNombre = new JTextField(15);
	private JTextField textoUsuario = new JTextField(15);
	private JPasswordField textoPassword = new JPasswordField(15);
	private JComboBox<TipoEmpleado> comboTipo = new JComboBox<>(TipoEmpleado.values());

	//Crear la ventana con la tabla de empleados y el formulario
	@SuppressWarnings("unused")
	public VentanaEmpleados(List<Empleado> empleados, Empleado empleadoActual) {
		this.empleados = empleados;
		this.empleadoActual = empleadoActual;

		setTitle("Gestión Hotel - Empleados");
		setSize(650, 450);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		String[] columnas = { "ID", "Nombre", "Usuario", "Tipo" };
		modeloTabla = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tablaEmpleados = new JTable(modeloTabla);
		tablaEmpleados.setRowHeight(25);
		tablaEmpleados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		add(new JScrollPane(tablaEmpleados), BorderLayout.CENTER);

		JPanel panelFormulario = new JPanel(new GridLayout(4, 2, 5, 5));
		panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del empleado"));
		panelFormulario.add(new JLabel("Nombre:"));
		panelFormulario.add(textoNombre);
		panelFormulario.add(new JLabel("Usuario:"));
		panelFormulario.add(textoUsuario);
		panelFormulario.add(new JLabel("Contraseña:"));
		panelFormulario.add(textoPassword);
		panelFormulario.add(new JLabel("Tipo:"));
		panelFormulario.add(comboTipo);

		JPanel panelBotones = new JPanel(new FlowLayout());
		JButton btnAlta = new JButton("Dar de alta");
		JButton btnModificar = new JButton("Modificar");
		JButton btnLimpiar = new JButton("Limpiar");
		panelBotones.add(btnAlta);
		panelBotones.add(btnModificar);
		panelBotones.add(btnLimpiar);

		JPanel panelAbajo = new JPanel(new BorderLayout());
		panelAbajo.add(panelFormulario, BorderLayout.CENTER);
		panelAbajo.add(panelBotones, BorderLayout.SOUTH);
		add(panelAbajo, BorderLayout.SOUTH);

		btnAlta.addActionListener(e -> darDeAlta());
		btnModificar.addActionListener(e -> modificar());
		btnLimpiar.addActionListener(e -> limpiarFormulario());
		tablaEmpleados.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				cargarSeleccionado();
			}
		});

		mostrarEmpleados();
		setVisible(true);
	}

	//Rellenar la tabla con todos los empleados
	private void mostrarEmpleados() {
		modeloTabla.setRowCount(0);
		for (Empleado e : empleados) {
			modeloTabla.addRow(new Object[] { e.getIdEmpleado(), e.getNombre(), e.getUsuario(), e.getTipo() });
		}
	}

	//Cargar en el formulario los datos del empleado seleccionado (la contraseña no se muestra nunca)
	private void cargarSeleccionado() {
		Empleado e = getSeleccionado();
		if (e == null) {
			return;
		}
		textoNombre.setText(e.getNombre());
		textoUsuario.setText(e.getUsuario());
		textoPassword.setText("");
		comboTipo.setSelectedItem(e.getTipo());
	}

	//Dar de alta un empleado nuevo con los datos del formulario
	private void darDeAlta() {
		String nombre = textoNombre.getText().trim();
		String usuario = textoUsuario.getText().trim();
		String password = new String(textoPassword.getPassword());
		if (nombre.isEmpty() || usuario.isEmpty() || password.isEmpty()) {
			Estilo.error(this, "Rellena nombre, usuario y contraseña.");
			return;
		}
		if (existeUsuario(usuario, null)) {
			Estilo.error(this, "Ya existe un empleado con ese usuario.");
			return;
		}
		TipoEmpleado tipo = (TipoEmpleado) comboTipo.getSelectedItem();
		Empleado nuevo = new Empleado(siguienteId(), nombre, usuario, password, tipo);
		try {
			EmpleadoDAO.insertarEmpleado(nuevo);
		} catch (SQLException ex) {
			Estilo.error(this, "No se ha podido guardar el empleado: " + ex.getMessage());
			return;
		}
		empleados.add(nuevo);
		mostrarEmpleados();
		limpiarFormulario();
	}

	//Modificar el empleado seleccionado; si la contraseña se deja vacía se mantiene la anterior
	private void modificar() {
		Empleado e = getSeleccionado();
		if (e == null) {
			Estilo.error(this, "Selecciona un empleado de la tabla.");
			return;
		}
		String nombre = textoNombre.getText().trim();
		String usuario = textoUsuario.getText().trim();
		String password = new String(textoPassword.getPassword());
		TipoEmpleado tipo = (TipoEmpleado) comboTipo.getSelectedItem();
		if (nombre.isEmpty() || usuario.isEmpty()) {
			Estilo.error(this, "El nombre y el usuario no pueden estar vacíos.");
			return;
		}
		if (existeUsuario(usuario, e)) {
			Estilo.error(this, "Ya existe otro empleado con ese usuario.");
			return;
		}
		if (e == empleadoActual && tipo != e.getTipo()) {
			Estilo.error(this, "No puedes cambiar tu propio tipo de empleado.");
			return;
		}
		String nombreAntes = e.getNombre();
		String usuarioAntes = e.getUsuario();
		String hashAntes = e.getPasswordHash();
		TipoEmpleado tipoAntes = e.getTipo();
		e.setNombre(nombre);
		e.setUsuario(usuario);
		e.setTipo(tipo);
		if (!password.isEmpty()) {
			e.setPassword(password);
		}
		try {
			EmpleadoDAO.modificarEmpleado(e);
		} catch (SQLException ex) {
			e.setNombre(nombreAntes);
			e.setUsuario(usuarioAntes);
			e.setPasswordHash(hashAntes);
			e.setTipo(tipoAntes);
			Estilo.error(this, "No se ha podido guardar el empleado: " + ex.getMessage());
			return;
		}
		mostrarEmpleados();
		limpiarFormulario();
	}

	//Vaciar el formulario y quitar la selección de la tabla
	private void limpiarFormulario() {
		tablaEmpleados.clearSelection();
		textoNombre.setText("");
		textoUsuario.setText("");
		textoPassword.setText("");
		comboTipo.setSelectedIndex(0);
	}

	//Devolver el empleado seleccionado en la tabla, o null
	private Empleado getSeleccionado() {
		int fila = tablaEmpleados.getSelectedRow();
		if (fila == -1) {
			return null;
		}
		return empleados.get(fila);
	}

	//Comprobar si otro empleado tiene ya ese usuario
	private boolean existeUsuario(String usuario, Empleado excepto) {
		for (Empleado e : empleados) {
			if (e != excepto && e.getUsuario().equalsIgnoreCase(usuario)) {
				return true;
			}
		}
		return false;
	}

	//Calcular el siguiente id libre
	private int siguienteId() {
		int max = 0;
		for (Empleado e : empleados) {
			max = Math.max(max, e.getIdEmpleado());
		}
		return max + 1;
	}
}