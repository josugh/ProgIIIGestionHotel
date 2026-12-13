package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import db.HabitacionesDAO;
import db.IncidenciaDAO;
import domain.AsignacionHabitaciones;
import domain.BusquedaHabitaciones;
import domain.Empleado;
import domain.EstadoHabitacion;
import domain.Habitacion;
import domain.Hotel;
import domain.IncidenciasHabitacion;
import domain.Reserva;
import domain.TipoEmpleado;
import domain.TipoHabitacion;
import hilos.HiloLimpieza;

public class PanelHabitaciones extends JFrame implements Refrescable {

	private static final long serialVersionUID = 1L;
	private static final String CARPETA_EXPORTACION = "exportaciones";

	private Hotel hotel;
	private List<Habitacion> habitaciones;
	private List<Habitacion> visibles = new ArrayList<>();
	private List<IncidenciasHabitacion> incidencias;
	private int siguienteIdIncidencia = 1;
	private boolean puedeGestionar;
	private DefaultTableModel modelo;
	private JTable tabla;
	private JTextField txtBuscar;
	private JComboBox<Object> cbEstado;
	private JLabel lblResumen;
	private JProgressBar barraProgreso;
	private JButton btnExportar;

	//Crear la ventana con el filtro, la tabla y los botones según los permisos del empleado
	@SuppressWarnings("unused")
	public PanelHabitaciones(Hotel hotel, Empleado empleado) {
		this.hotel = hotel;
		this.habitaciones = hotel.getHabitaciones();
		this.incidencias = hotel.getIncidencias();
		this.puedeGestionar = empleado.tienePermiso(TipoEmpleado.ADMINISTRACION);
		for (IncidenciasHabitacion inc : incidencias) {
			siguienteIdIncidencia = Math.max(siguienteIdIncidencia, inc.getIdIncidencia() + 1);
		}
		setTitle("Habitaciones");
		setSize(960, 600);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel panelArriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
		txtBuscar = new JTextField(8);
		cbEstado = new JComboBox<>();
		cbEstado.addItem("Todos");
		for (EstadoHabitacion e : EstadoHabitacion.values()) {
			cbEstado.addItem(e);
		}
		panelArriba.add(new JLabel("Buscar por número:"));
		panelArriba.add(txtBuscar);
		panelArriba.add(new JLabel("Estado:"));
		panelArriba.add(cbEstado);

		modelo = new DefaultTableModel(new String[] { "Número", "Planta", "Tipo", "Capacidad", "Precio/noche", "Estado" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabla = new JTable(modelo);
		tabla.setRowHeight(24);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.getTableHeader().setReorderingAllowed(false);
		tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				setHorizontalAlignment(CENTER);
				if (!isSelected) {
					c.setBackground(Estilo.color(visibles.get(row).getEstado()));
				}
				return c;
			}
		});

		JPanel panelBotones = new JPanel(new GridLayout(3, 3, 5, 5));
		panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		JButton btnAnadir = new JButton("Añadir");
		JButton btnEditar = new JButton("Editar");
		JButton btnEliminar = new JButton("Eliminar");
		JButton btnTarifas = new JButton("Tarifas");
		JButton btnIncidencia = new JButton("Nueva incidencia");
		JButton btnVerIncidencias = new JButton("Ver incidencias");
		JButton btnHistorial = new JButton("Historial tarifas");
		JButton btnGrupo = new JButton("Buscar para grupo");
		btnExportar = new JButton("Exportar CSV");
		panelBotones.add(btnAnadir);
		panelBotones.add(btnEditar);
		panelBotones.add(btnEliminar);
		panelBotones.add(btnTarifas);
		panelBotones.add(btnIncidencia);
		panelBotones.add(btnVerIncidencias);
		panelBotones.add(btnHistorial);
		panelBotones.add(btnGrupo);
		panelBotones.add(btnExportar);

		for (JButton b : new JButton[] { btnAnadir, btnEditar, btnEliminar, btnTarifas }) {
			b.setEnabled(puedeGestionar);
			if (!puedeGestionar) {
				b.setToolTipText("Solo Administración y Gerencia");
			}
		}

		lblResumen = new JLabel();
		lblResumen.setBorder(BorderFactory.createEmptyBorder(0, 8, 5, 8));

		barraProgreso = new JProgressBar(0, 100);
		barraProgreso.setStringPainted(true);
		barraProgreso.setVisible(false);

		JPanel panelAbajo = new JPanel(new BorderLayout());
		panelAbajo.add(barraProgreso, BorderLayout.NORTH);
		panelAbajo.add(panelBotones, BorderLayout.CENTER);
		panelAbajo.add(lblResumen, BorderLayout.SOUTH);

		add(panelArriba, BorderLayout.NORTH);
		add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(panelAbajo, BorderLayout.SOUTH);

		txtBuscar.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				cargarTabla();
			}
		});

		cbEstado.addActionListener(e -> cargarTabla());

		tabla.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					if (puedeGestionar) {
						editar();
					} else {
						verIncidencias();
					}
				}
			}
		});

		tabla.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_DELETE && puedeGestionar) {
					eliminar();
				}
			}
		});

		btnAnadir.addActionListener(e -> anadir());
		btnEditar.addActionListener(e -> editar());
		btnEliminar.addActionListener(e -> eliminar());
		btnTarifas.addActionListener(e -> cambiarTarifas());
		btnIncidencia.addActionListener(e -> nuevaIncidencia());
		btnVerIncidencias.addActionListener(e -> verIncidencias());
		btnHistorial.addActionListener(e -> verHistorialTarifas());
		btnGrupo.addActionListener(e -> buscarParaGrupo());
		btnExportar.addActionListener(e -> exportarCSV());

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowActivated(WindowEvent e) {
				cargarTabla();
			}
		});

		cargarTabla();
	}

	//Volver a cargar la tabla cuando otra ventana cambia algo
	@Override
	public void refrescar() {
		cargarTabla();
	}

	//Iniciar la limpieza de una habitación
	public static void iniciarLimpieza(Habitacion h) {
		HiloLimpieza.iniciar(h);
	}

	//Iniciar la limpieza teniendo en cuenta las reservas para el estado final
	public static void iniciarLimpieza(Habitacion h, List<Reserva> reservas) {
		HiloLimpieza.iniciar(h, reservas);
	}

	//Rellenar la tabla con las habitaciones que cumplen el filtro y mantener la selección
	private void cargarTabla() {
		String texto = txtBuscar.getText().trim();
		Object estado = cbEstado.getSelectedItem();
		int fila = tabla.getSelectedRow();
		Habitacion anterior = fila == -1 ? null : visibles.get(fila);
		visibles.clear();
		for (Habitacion h : habitaciones) {
			boolean coincideNumero = String.valueOf(h.getNumero()).contains(texto);
			boolean coincideEstado = estado.equals("Todos") || h.getEstado() == estado;
			if (coincideNumero && coincideEstado) {
				visibles.add(h);
			}
		}
		modelo.setRowCount(0);
		for (Habitacion h : visibles) {
			String textoEstado = h.getEstado().toString();
			if (HiloLimpieza.estaEnLimpieza(h)) {
				textoEstado += " (" + HiloLimpieza.segundosRestantes(h) + " s)";
			}
			modelo.addRow(new Object[] { h.getNumero(), h.getPlanta(), h.getTipo(), h.getTipo().getCapacidad() + " pers.", Estilo.euros(h.getPrecioNoche()), textoEstado });
		}
		int nuevaFila = visibles.indexOf(anterior);
		if (nuevaFila != -1) {
			tabla.setRowSelectionInterval(nuevaFila, nuevaFila);
		}
		actualizarResumen();
	}

	//Contar las habitaciones de cada estado y calcular la ocupación
	private void actualizarResumen() {
		int[] contador = new int[EstadoHabitacion.values().length];
		for (Habitacion h : habitaciones) {
			contador[h.getEstado().ordinal()]++;
		}
		String texto = "Total: " + habitaciones.size();
		for (EstadoHabitacion e : EstadoHabitacion.values()) {
			texto += "   |   " + e + ": " + contador[e.ordinal()];
		}
		int ocupacion = habitaciones.isEmpty() ? 0 : contador[EstadoHabitacion.OCUPADA.ordinal()] * 100 / habitaciones.size();
		texto += "   |   Ocupación: " + ocupacion + " %";
		lblResumen.setText(texto);
	}

	//Devolver la habitación seleccionada o avisar si no hay ninguna
	private Habitacion seleccionada() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			Estilo.aviso(this, "Selecciona una habitación de la tabla.");
			return null;
		}
		return visibles.get(fila);
	}

	//Formulario para crear o editar una habitación; devuelve null si se cancela o hay errores
	private Habitacion formulario(Habitacion h) {
		JTextField txtNumero = new JTextField(h == null ? "" : String.valueOf(h.getNumero()));
		JTextField txtPlanta = new JTextField(h == null ? "" : String.valueOf(h.getPlanta()));
		JComboBox<TipoHabitacion> cbTipo = new JComboBox<>(TipoHabitacion.values());
		JTextField txtPrecio = new JTextField(h == null ? "" : String.valueOf(h.getPrecioNoche()));
		if (h != null) {
			txtNumero.setEditable(false);
			cbTipo.setSelectedItem(h.getTipo());
		}

		Object[] campos = { "Número:", txtNumero, "Planta:", txtPlanta, "Tipo:", cbTipo, "Precio por noche:", txtPrecio,
				"El estado lo cambian las reservas, el check-in/out y las incidencias." };
		int opcion = JOptionPane.showConfirmDialog(this, campos, h == null ? "Nueva habitación" : "Editar habitación " + h.getNumero(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (opcion != JOptionPane.OK_OPTION) {
			return null;
		}

		int numero;
		int planta;
		double precio;
		try {
			numero = Integer.parseInt(txtNumero.getText().trim());
			planta = Integer.parseInt(txtPlanta.getText().trim());
			precio = Double.parseDouble(txtPrecio.getText().trim().replace(",", "."));
		} catch (NumberFormatException e) {
			Estilo.error(this, "Número, planta y precio tienen que ser números.");
			return null;
		}
		if (numero <= 0 || planta < 0 || precio <= 0) {
			Estilo.error(this, "El número y el precio deben ser mayores que 0 y la planta no puede ser negativa.");
			return null;
		}
		if (h == null && BusquedaHabitaciones.buscarPorNumero(habitaciones, numero) != null) {
			Estilo.error(this, "Ya existe la habitación " + numero + ".");
			return null;
		}
		return new Habitacion(numero, planta, (TipoHabitacion) cbTipo.getSelectedItem(), precio, h == null ? EstadoHabitacion.DISPONIBLE : h.getEstado());
	}

	//Añadir una habitación nueva
	private void anadir() {
		Habitacion nueva = formulario(null);
		if (nueva == null) {
			return;
		}
		if (!guardarEnBD(() -> HabitacionesDAO.insertarHabitacion(nueva))) {
			return;
		}
		habitaciones.add(nueva);
		cargarTabla();
	}

	//Editar la planta, el tipo y el precio de la habitación seleccionada
	private void editar() {
		Habitacion h = seleccionada();
		if (h == null) {
			return;
		}
		Habitacion datos = formulario(h);
		if (datos == null) {
			return;
		}
		h.setPlanta(datos.getPlanta());
		h.setTipo(datos.getTipo());
		h.actualizarPrecio(datos.getPrecioNoche());
		guardarEnBD(() -> HabitacionesDAO.modificarHabitacion(h));
		cargarTabla();
	}

	//Eliminar la habitación seleccionada si no aparece en ninguna reserva
	private void eliminar() {
		Habitacion h = seleccionada();
		if (h == null) {
			return;
		}
		if (hotel.tieneReservasActivas(h)) {
			Estilo.error(this, "La habitación " + h.getNumero() + " tiene reservas activas y no se puede eliminar.");
			return;
		}
		for (Reserva r : hotel.getReservas()) {
			if (r.getHabitacion() == h) {
				Estilo.error(this, "La habitación " + h.getNumero() + " aparece en reservas anteriores y no se puede eliminar.");
				return;
			}
		}
		if (!Estilo.confirmar(this, "¿Eliminar la habitación " + h.getNumero() + " y sus incidencias?")) {
			return;
		}
		if (!guardarEnBD(() -> HabitacionesDAO.eliminarHabitacion(h.getNumero()))) {
			return;
		}
		incidencias.removeIf(inc -> inc.getHabitacion() == h);
		habitaciones.remove(h);
		cargarTabla();
	}

	//Cambiar el precio de todas las habitaciones de un tipo
	private void cambiarTarifas() {
		JComboBox<TipoHabitacion> cbTipo = new JComboBox<>(TipoHabitacion.values());
		JTextField txtPrecio = new JTextField();
		Object[] campos = { "Tipo de habitación:", cbTipo, "Nuevo precio por noche:", txtPrecio };
		int opcion = JOptionPane.showConfirmDialog(this, campos, "Cambiar tarifas", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (opcion != JOptionPane.OK_OPTION) {
			return;
		}
		double precio;
		try {
			precio = Double.parseDouble(txtPrecio.getText().trim().replace(",", "."));
		} catch (NumberFormatException e) {
			Estilo.error(this, "El precio tiene que ser un número.");
			return;
		}
		if (precio <= 0) {
			Estilo.error(this, "El precio tiene que ser mayor que 0.");
			return;
		}
		TipoHabitacion tipo = (TipoHabitacion) cbTipo.getSelectedItem();
		int cambiadas = 0;
		for (Habitacion h : habitaciones) {
			if (h.getTipo() == tipo) {
				h.actualizarPrecio(precio);
				cambiadas++;
			}
		}
		guardarEnBD(() -> HabitacionesDAO.actualizarPrecioPorTipo(tipo, precio));
		cargarTabla();
		Estilo.info(this, "Se ha cambiado el precio de " + cambiadas + " habitaciones de tipo " + tipo + ".");
	}

	//Mostrar los cambios de precio de la habitación seleccionada
	private void verHistorialTarifas() {
		Habitacion h = seleccionada();
		if (h == null) {
			return;
		}
		List<Object[]> filas;
		try {
			filas = HabitacionesDAO.obtenerHistorialTarifas(h.getNumero());
		} catch (SQLException e) {
			Estilo.error(this, "No se ha podido leer el historial: " + e.getMessage());
			return;
		}
		if (filas.isEmpty()) {
			Estilo.info(this, "La habitación " + h.getNumero() + " no ha cambiado de precio.");
			return;
		}
		DefaultTableModel modeloHistorial = new DefaultTableModel(new String[] { "Fecha", "Precio anterior", "Precio nuevo", "Diferencia" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		for (Object[] fila : filas) {
			double anterior = (double) fila[1];
			double nuevo = (double) fila[2];
			String diferencia = (nuevo > anterior ? "+" : "") + Estilo.euros(nuevo - anterior);
			modeloHistorial.addRow(new Object[] { fila[0], Estilo.euros(anterior), Estilo.euros(nuevo), diferencia });
		}
		JTable tablaHistorial = new JTable(modeloHistorial);
		tablaHistorial.setRowHeight(22);
		JScrollPane scroll = new JScrollPane(tablaHistorial);
		scroll.setPreferredSize(new Dimension(420, 160));
		JOptionPane.showMessageDialog(this, scroll, "Historial de tarifas de la habitación " + h.getNumero(), JOptionPane.PLAIN_MESSAGE);
	}

	//Abrir una incidencia en la habitación seleccionada y ponerla en mantenimiento
	private void nuevaIncidencia() {
		Habitacion h = seleccionada();
		if (h == null) {
			return;
		}
		if (h.getEstado() == EstadoHabitacion.OCUPADA) {
			Estilo.error(this, "No se puede poner en mantenimiento una habitación ocupada.");
			return;
		}
		if (HiloLimpieza.estaEnLimpieza(h)) {
			Estilo.aviso(this, "La habitación " + h.getNumero() + " se está limpiando. Espera a que termine.");
			return;
		}
		if (h.getEstado() == EstadoHabitacion.RESERVADA
				&& !Estilo.confirmar(this, "La habitación " + h.getNumero() + " está reservada. ¿Ponerla igualmente en mantenimiento?")) {
			return;
		}
		String texto = JOptionPane.showInputDialog(this, "Describe la incidencia de la habitación " + h.getNumero() + ":", "Nueva incidencia", JOptionPane.QUESTION_MESSAGE);
		if (texto == null) {
			return;
		}
		if (texto.trim().isEmpty()) {
			Estilo.error(this, "La descripción no puede estar vacía.");
			return;
		}
		IncidenciasHabitacion inc = new IncidenciasHabitacion(siguienteIdIncidencia++, h, texto.trim(), LocalDate.now(), false);
		inc.abrir();
		incidencias.add(inc);
		guardarEnBD(() -> {
			IncidenciaDAO.insertarIncidencia(inc);
			HabitacionesDAO.guardarEstado(h);
		});
		cargarTabla();
	}

	//Ver las incidencias de la habitación seleccionada y resolverlas, editarlas o eliminarlas
	private void verIncidencias() {
		Habitacion h = seleccionada();
		if (h == null) {
			return;
		}
		List<IncidenciasHabitacion> lista = new ArrayList<>();
		for (IncidenciasHabitacion inc : incidencias) {
			if (inc.getHabitacion() == h) {
				lista.add(inc);
			}
		}
		if (lista.isEmpty()) {
			Estilo.info(this, "La habitación " + h.getNumero() + " no tiene incidencias.");
			return;
		}
		JList<IncidenciasHabitacion> jlist = new JList<>(lista.toArray(new IncidenciasHabitacion[0]));
		jlist.setVisibleRowCount(6);
		String[] botones = { "Resolver", "Editar", "Eliminar", "Cerrar" };
		int opcion = JOptionPane.showOptionDialog(this, new JScrollPane(jlist), "Incidencias de la habitación " + h.getNumero(), JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, botones, botones[3]);
		if (opcion < 0 || opcion > 2) {
			return;
		}
		IncidenciasHabitacion inc = jlist.getSelectedValue();
		if (inc == null) {
			Estilo.aviso(this, "Selecciona una incidencia.");
			return;
		}
		if (opcion == 0) {
			if (inc.isResuelta()) {
				Estilo.aviso(this, "Esa incidencia ya está resuelta.");
				return;
			}
			inc.resolver();
			guardarEnBD(() -> IncidenciaDAO.resolverIncidencia(inc));
		} else if (opcion == 1) {
			String texto = (String) JOptionPane.showInputDialog(this, "Nueva descripción:", "Editar incidencia", JOptionPane.PLAIN_MESSAGE, null, null, inc.getDescripcion());
			if (texto == null) {
				return;
			}
			if (texto.trim().isEmpty()) {
				Estilo.error(this, "La descripción no puede estar vacía.");
				return;
			}
			inc.setDescripcion(texto.trim());
			guardarEnBD(() -> IncidenciaDAO.modificarIncidencia(inc));
			return;
		} else {
			if (!Estilo.confirmar(this, "¿Eliminar la incidencia \"" + inc.getDescripcion() + "\"?")) {
				return;
			}
			incidencias.remove(inc);
			guardarEnBD(() -> IncidenciaDAO.eliminarIncidencia(inc.getIdIncidencia()));
		}
		recalcularEstado(h);
		guardarEnBD(() -> HabitacionesDAO.guardarEstado(h));
		cargarTabla();
	}

	//Mantenimiento si quedan incidencias pendientes; si no, DISPONIBLE o RESERVADA según sus reservas
	private void recalcularEstado(Habitacion h) {
		for (IncidenciasHabitacion inc : incidencias) {
			if (inc.getHabitacion() == h && !inc.isResuelta()) {
				h.cambiarEstado(EstadoHabitacion.MANTENIMIENTO);
				return;
			}
		}
		if (h.getEstado() == EstadoHabitacion.MANTENIMIENTO) {
			h.cambiarEstado(EstadoHabitacion.DISPONIBLE);
		}
		if (h.getEstado() == EstadoHabitacion.DISPONIBLE && hotel.tieneReservasActivas(h)) {
			h.cambiarEstado(EstadoHabitacion.RESERVADA);
		}
	}

	//Buscar la combinación de habitaciones libres más barata para un grupo
	private void buscarParaGrupo() {
		JTextField txtPersonas = new JTextField("4");
		JSpinner selEntrada = Estilo.selectorFecha(LocalDate.now());
		JSpinner selSalida = Estilo.selectorFecha(LocalDate.now().plusDays(1));
		Object[] campos = { "Número de personas:", txtPersonas, "Entrada:", selEntrada, "Salida:", selSalida };
		int opcion = JOptionPane.showConfirmDialog(this, campos, "Buscar habitaciones para un grupo", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (opcion != JOptionPane.OK_OPTION) {
			return;
		}
		int personas;
		try {
			personas = Integer.parseInt(txtPersonas.getText().trim());
		} catch (NumberFormatException e) {
			Estilo.error(this, "El número de personas tiene que ser un número entero.");
			return;
		}
		LocalDate entrada = Estilo.leerFecha(selEntrada);
		LocalDate salida = Estilo.leerFecha(selSalida);
		if (personas < 2) {
			Estilo.error(this, "Un grupo tiene que ser de al menos 2 personas.");
			return;
		}
		if (!salida.isAfter(entrada)) {
			Estilo.error(this, "La salida tiene que ser posterior a la entrada.");
			return;
		}
		List<Habitacion> asignadas = AsignacionHabitaciones.mejorAsignacion(hotel.habitacionesLibres(entrada, salida), personas);
		if (asignadas == null) {
			Estilo.aviso(this, "No hay habitaciones libres suficientes para " + personas + " personas en esas fechas.");
			return;
		}
		long noches = ChronoUnit.DAYS.between(entrada, salida);
		double precioNoche = AsignacionHabitaciones.precioNoche(asignadas);
		String texto = "Combinación más barata para " + personas + " personas:\n\n";
		for (Habitacion h : asignadas) {
			texto += "  Habitación " + h.getNumero() + " (" + h.getTipo() + ", " + h.getTipo().getCapacidad() + " pers.) - " + Estilo.euros(h.getPrecioNoche()) + "/noche\n";
		}
		texto += "\nCapacidad total: " + AsignacionHabitaciones.capacidad(asignadas) + " personas";
		texto += "\nPrecio por noche: " + Estilo.euros(precioNoche);
		texto += "\nTotal " + noches + " noches: " + Estilo.euros(precioNoche * noches);
		Estilo.info(this, texto);
	}

	//Exportar habitaciones e incidencias a CSV en un hilo aparte con barra de progreso
	private void exportarCSV() {
		List<Habitacion> copiaHabitaciones = new ArrayList<>(habitaciones);
		List<IncidenciasHabitacion> copiaIncidencias = new ArrayList<>(incidencias);
		btnExportar.setEnabled(false);
		barraProgreso.setValue(0);
		barraProgreso.setString("Exportando...");
		barraProgreso.setVisible(true);

		Thread hilo = new Thread(() -> {
			File carpeta = new File(CARPETA_EXPORTACION);
			carpeta.mkdirs();
			int total = copiaHabitaciones.size() + copiaIncidencias.size();
			int hechas = 0;
			try (PrintWriter outHab = new PrintWriter(new File(carpeta, "habitaciones.csv"));
					PrintWriter outInc = new PrintWriter(new File(carpeta, "incidencias.csv"))) {
				outHab.println("numero;planta;tipo;capacidad;precio_noche;estado");
				for (Habitacion h : copiaHabitaciones) {
					outHab.println(h.getNumero() + ";" + h.getPlanta() + ";" + h.getTipo() + ";" + h.getTipo().getCapacidad() + ";" + h.getPrecioNoche() + ";" + h.getEstado());
					hechas++;
					actualizarProgreso(hechas, total);
					Thread.sleep(150);
				}
				outInc.println("id;habitacion;fecha_apertura;descripcion;resuelta;fecha_resolucion");
				for (IncidenciasHabitacion inc : copiaIncidencias) {
					outInc.println(inc.getIdIncidencia() + ";" + inc.getHabitacion().getNumero() + ";" + inc.getFechaApertura() + ";" + inc.getDescripcion().replace(";", ",") + ";" + (inc.isResuelta() ? "Sí" : "No") + ";" + (inc.getFechaResolucion() == null ? "" : inc.getFechaResolucion()));
					hechas++;
					actualizarProgreso(hechas, total);
					Thread.sleep(150);
				}
			} catch (IOException | InterruptedException e) {
				SwingUtilities.invokeLater(() -> {
					barraProgreso.setString("Exportación interrumpida");
					btnExportar.setEnabled(true);
					Estilo.error(this, "No se ha podido exportar: " + e.getMessage());
				});
				return;
			}
			SwingUtilities.invokeLater(() -> {
				barraProgreso.setValue(100);
				barraProgreso.setString("Exportado en la carpeta " + CARPETA_EXPORTACION + " (habitaciones.csv e incidencias.csv)");
				btnExportar.setEnabled(true);
			});
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	//Actualizar la barra de progreso desde el hilo de exportación
	private void actualizarProgreso(int hechas, int total) {
		int progreso = total == 0 ? 100 : hechas * 100 / total;
		SwingUtilities.invokeLater(() -> {
			barraProgreso.setValue(progreso);
			barraProgreso.setString("Exportando " + hechas + " de " + total);
		});
	}

	//Ejecutar una operación en la base de datos, mostrar el error si falla y refrescar las demás ventanas
	private boolean guardarEnBD(OperacionBD operacion) {
		try {
			operacion.ejecutar();
			Refrescable.refrescarVentanas(this);
			return true;
		} catch (SQLException e) {
			Estilo.error(this, "No se ha podido guardar en la base de datos: " + e.getMessage());
			return false;
		}
	}

	private interface OperacionBD {
		void ejecutar() throws SQLException;
	}
}