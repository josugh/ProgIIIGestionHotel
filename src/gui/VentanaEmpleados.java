package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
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
		setSize(700, 580); 
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		getContentPane().setBackground(Tema.FONDO); 
		add(Tema.cabecera("Empleados", "Alta, modificación y consulta del personal del hotel"), BorderLayout.NORTH);

		String[] columnas = { "ID", "Nombre", "Usuario", "Tipo" };
		modeloTabla = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tablaEmpleados = new JTable(modeloTabla);
		tablaEmpleados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane scrollTabla = new JScrollPane(tablaEmpleados); 
		Tema.estilizarTabla(tablaEmpleados, scrollTabla); 
		tablaEmpleados.getColumnModel().getColumn(0).setMaxWidth(60); 
		tablaEmpleados.getColumnModel().getColumn(3).setCellRenderer(new RendererTipo());
		JPanel panelTabla = new JPanel(new BorderLayout()); 
		panelTabla.setBackground(Tema.FONDO); 
		panelTabla.setBorder(BorderFactory.createEmptyBorder(12, 15, 8, 15)); 
		panelTabla.add(scrollTabla, BorderLayout.CENTER); 
		add(panelTabla, BorderLayout.CENTER); 

		//PANEL ABAJO -> FORMULARIO
		JPanel panelFormulario = new JPanel(new GridLayout(4, 2, 10, 8)); 
		panelFormulario.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Datos del empleado"), BorderFactory.createEmptyBorder(6, 10, 8, 10))); // TEMA: margen interior
		panelFormulario.setBackground(Color.WHITE);
		Tema.estilizarCampo(textoNombre); 
		Tema.estilizarCampo(textoUsuario);
		Tema.estilizarCampo(textoPassword); 
		comboTipo.setFont(Tema.NORMAL); 
		comboTipo.setBackground(Color.WHITE); 
		panelFormulario.add(Tema.etiqueta("Nombre:")); 
		panelFormulario.add(textoNombre);
		panelFormulario.add(Tema.etiqueta("Usuario:")); 
		panelFormulario.add(textoUsuario);
		panelFormulario.add(Tema.etiqueta("Contraseña:")); 
		panelFormulario.add(textoPassword);
		panelFormulario.add(Tema.etiqueta("Tipo:")); 
		panelFormulario.add(comboTipo);

		JPanel panelBotones = new JPanel(new FlowLayout());
		panelBotones.setOpaque(false); 
		JButton btnAlta = Tema.boton("Dar de alta", Tema.PRIMARIO); 
		JButton btnModificar = Tema.boton("Modificar", Tema.PRIMARIO); 
		JButton btnEliminar = Tema.boton("Eliminar", Tema.PELIGRO); 
		
		JButton btnLimpiar = Tema.boton("Limpiar", Tema.SECUNDARIO); 
		JButton btnVolver = Tema.boton("Volver", Tema.SECUNDARIO); 
		panelBotones.add(btnAlta);
		panelBotones.add(btnModificar);
		panelBotones.add(btnEliminar);
		panelBotones.add(btnLimpiar);
		panelBotones.add(btnVolver);

		JPanel panelAbajo = new JPanel(new BorderLayout());
		panelAbajo.setBackground(Tema.FONDO); // TEMA
		panelAbajo.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15)); 
		panelAbajo.add(panelFormulario, BorderLayout.CENTER);
		panelAbajo.add(panelBotones, BorderLayout.SOUTH);
		add(panelAbajo, BorderLayout.SOUTH);

		btnAlta.addActionListener(e -> darDeAlta());
		btnModificar.addActionListener(e -> modificar());
		btnEliminar.addActionListener(e -> eliminar());
		
		btnLimpiar.addActionListener(e -> limpiarFormulario());
		
		btnVolver.addActionListener(e -> dispose());  //AYUDADDO POR LA IA    
		//setVisible(false) /Solo la esconde; sigue ocupando recursos
		// Al seleccionar una fila se cargan sus datos en el formulario 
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
			JOptionPane.showMessageDialog(this, "No se ha podido guardar el empleado: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
		// si la contraseña se deja vacía, se mantiene la que tenía
		String nuevoHash = password.isEmpty() ? e.getPasswordHash() : Empleado.hashear(password);

		try {
			EmpleadoDAO.modificarEmpleado(e.getIdEmpleado(), nombre, usuario, nuevoHash, tipo);
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "No se ha podido modificar el empleado: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		e.setNombre(nombre);
		e.setUsuario(usuario);
		e.setTipo(tipo);
		e.setPasswordHash(nuevoHash);
		mostrarEmpleados();
		limpiarFormulario();
	}

	private void eliminar() {
		Empleado e = getSeleccionado();
		if (e == null) {
			JOptionPane.showMessageDialog(this, "Selecciona un empleado de la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (e == empleadoActual) {
			JOptionPane.showMessageDialog(this, "No puedes eliminarte a ti mismo.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		int respuesta = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres eliminar a " + e.getNombre() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
		if (respuesta != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			EmpleadoDAO.eliminarEmpleado(e.getIdEmpleado());
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "No se ha podido eliminar el empleado: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		empleados.remove(e);
		mostrarEmpleados();
		limpiarFormulario();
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

	private void limpiarFormulario() {
		tablaEmpleados.clearSelection();
		textoNombre.setText("");
		textoUsuario.setText("");
		textoPassword.setText("");
		comboTipo.setSelectedIndex(0);
	}

	// RENDERER TEMA->  (gerencia dorado, administración burdeos claro, recepción gris)
	private static class RendererTipo extends Tema.RendererFilas {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setHorizontalAlignment(SwingConstants.CENTER);
			setFont(Tema.NEGRITA);
			if (!isSelected && value instanceof TipoEmpleado) {
				switch ((TipoEmpleado) value) {
				case GERENCIA:
					c.setBackground(new Color(250, 236, 190));
					break;
				case ADMINISTRACION:
					c.setBackground(new Color(240, 220, 224));
					break;
				default:
					c.setBackground(Estilo.GRIS);
					break;
				}
			}
			return c;
		}
		
		//HE SIDO ASISTIDO CON LA IA PARA SER MAS EFICIENTE Y DEJAR VISUALMENTE MEJOR ESTE VENTANA A LA HORA DE IMPLEMENTAR LA CLASE TEMA ( UNAI)

	}
}