package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import db.HabitacionesDAO;
import db.ReservaDAO;
import domain.Cliente;
import domain.EstadoHabitacion;
import domain.EstadoReserva;
import domain.Habitacion;
import domain.Reserva;

public class VentanaReservas extends JFrame implements Refrescable {

    private static final long serialVersionUID = 1L;

    private List<Cliente> clientes;
    private List<Habitacion> habitaciones;
    private List<Reserva> reservas;

    private JTable tablaReservas;
    private DefaultTableModel modeloTabla;
    private TableRowSorter<DefaultTableModel> ordenador;

    private JTextField txtBuscar;
    private JComboBox<Object> cbEstado;

    // Crear la ventana y cargar las reservas
    public VentanaReservas(List<Cliente> clientes,
            List<Habitacion> habitaciones, List<Reserva> reservas) {

        this.clientes = clientes;
        this.habitaciones = habitaciones;
        this.reservas = reservas;

        setTitle("Gestión de Reservas");
        setSize(1050, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarComponentes();
        mostrarReservas();
    }

    // Actualizar la tabla cuando otra ventana cambia algo
    @Override
    public void refrescar() {
        mostrarReservas();
    }

    // Crear los componentes de la ventana
    private void inicializarComponentes() {

        setLayout(new BorderLayout());

        String[] columnas = {
                "ID", "Cliente", "Habitación", "Entrada",
                "Salida", "Huéspedes", "Noches", "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaReservas = new JTable(modeloTabla);
        tablaReservas.setRowHeight(25);
        tablaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        ordenador = new TableRowSorter<>(modeloTabla);
        tablaReservas.setRowSorter(ordenador);

        tablaReservas.setDefaultRenderer(Object.class, new Estilo.RendererEstado());

        add(new JScrollPane(tablaReservas), BorderLayout.CENTER);

        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout());

        txtBuscar = new JTextField(20);

        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrarTodos = new JButton("Mostrar todos");

        cbEstado = new JComboBox<>();
        cbEstado.addItem("Todos");

        for (EstadoReserva estado : EstadoReserva.values()) {
            cbEstado.addItem(estado);
        }

        panelBusqueda.add(new JLabel("Buscar reserva:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(new JLabel("Estado:"));
        panelBusqueda.add(cbEstado);
        panelBusqueda.add(btnMostrarTodos);

        add(panelBusqueda, BorderLayout.NORTH);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout());

        JButton btnCrear = new JButton("Crear reserva");
        JButton btnModificar = new JButton("Modificar");
        JButton btnCancelar = new JButton("Cancelar reserva");

        panelBotones.add(btnCrear);
        panelBotones.add(btnModificar);
        panelBotones.add(btnCancelar);

        add(panelBotones, BorderLayout.SOUTH);

        // Eventos de los botones
        btnCrear.addActionListener(e -> crearReserva());
        btnModificar.addActionListener(e -> modificarReserva());
        btnCancelar.addActionListener(e -> cancelarReserva());
        btnBuscar.addActionListener(e -> buscarReserva());

        btnMostrarTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cbEstado.setSelectedIndex(0);
            ordenador.setRowFilter(null);
        });

        cbEstado.addActionListener(e -> buscarReserva());
        txtBuscar.addActionListener(e -> buscarReserva());

        // Modificar una reserva mediante doble clic
        tablaReservas.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    modificarReserva();
                }
            }
        });

        // Actualizar la tabla al activar la ventana
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowActivated(WindowEvent e) {
                mostrarReservas();
            }
        });
    }

    // Mostrar todas las reservas en la tabla
    public void mostrarReservas() {

        modeloTabla.setRowCount(0);

        for (Reserva r : reservas) {

            modeloTabla.addRow(new Object[] {
                    r.getIdReserva(),
                    r.getCliente().mostrarInformacion(),
                    nombreHabitacion(r.getHabitacion()),
                    r.getFechaEntrada(),
                    r.getFechaSalida(),
                    r.getNumeroHuespedes(),
                    r.calcularNoches(),
                    r.getEstadoReserva()
            });
        }
    }

    // Buscar una reserva por texto y estado
    public void buscarReserva() {

        List<RowFilter<DefaultTableModel, Integer>> filtros =
                new ArrayList<>();

        String texto = txtBuscar.getText().trim();

        if (!texto.isEmpty()) {

            filtros.add(RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(texto),
                    0, 1, 2, 3, 4, 7));
        }
        Object estado = cbEstado.getSelectedItem();

        if (estado instanceof EstadoReserva) {
            filtros.add(new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel,
                        ? extends Integer> fila) {
                    return fila.getValue(7) == estado;
                }
            });
        }

        if (filtros.isEmpty()) {
            ordenador.setRowFilter(null);
        } else {
            ordenador.setRowFilter(RowFilter.andFilter(filtros));
        }
    }

    // Crear una reserva y guardarla en la base de datos
    public void crearReserva() {
        Reserva nueva = formularioReserva(null);
        if (nueva == null) {
            return;
        }

        try {

            ReservaDAO.insertarReserva(nueva);
            reservas.add(nueva);
            actualizarEstadoHabitacion(nueva.getHabitacion());
            mostrarReservas();
            Refrescable.refrescarVentanas(this);
            Estilo.info(this, "Reserva creada correctamente.");

        } catch (SQLException e) {
            Estilo.error(this, "Error al guardar la reserva: " + e.getMessage());
        }
    }

    // Modificar una reserva y actualizar la base de datos
    public void modificarReserva() {

        Reserva original = obtenerReservaSeleccionada();
        if (original == null) {
            return;
        }

        if (!sePuedeModificar(original)) {
            Estilo.aviso(this,"No se puede modificar una reserva cancelada, "
                    + "finalizada o en curso.");

            return;
        }

        Reserva nueva = formularioReserva(original);
        if (nueva == null || !sePuedeModificar(original)) {
            return;
        }
        Habitacion anterior = original.getHabitacion();
        nueva.setEstadoReserva(original.getEstadoReserva());

        try {

            ReservaDAO.modificarReserva(nueva);
            
            original.modificarCliente(nueva.getCliente());
            original.modificarHabitacion(nueva.getHabitacion());

            original.modificarFechas(
                    nueva.getFechaEntrada(),
                    nueva.getFechaSalida());

            original.setNumeroHuespedes(
                    nueva.getNumeroHuespedes());

            actualizarEstadoHabitacion(anterior);
            actualizarEstadoHabitacion(original.getHabitacion());

            mostrarReservas();

            Refrescable.refrescarVentanas(this);

            Estilo.info(this, "Reserva modificada correctamente.");

        } catch (SQLException e) {
            Estilo.error(this, "Error al modificar la reserva: " + e.getMessage());
        }
    }

    // Cancelar una reserva y guardar su nuevo estado
    public void cancelarReserva() {

        Reserva reserva = obtenerReservaSeleccionada();
        if (reserva == null) {
            return;
        }
        if (!sePuedeModificar(reserva)) {
            Estilo.aviso(this, "Esta reserva no se puede cancelar.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(  this, "¿Quieres cancelar la reserva "
                + reserva.getIdReserva() + "?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION && sePuedeModificar(reserva)) {

            Reserva cancelada = new Reserva(
                    reserva.getIdReserva(),
                    reserva.getCliente(),
                    reserva.getHabitacion(),
                    reserva.getFechaEntrada(),
                    reserva.getFechaSalida(),
                    reserva.getNumeroHuespedes());

            cancelada.cancelarReserva();

            try {

                ReservaDAO.modificarReserva(cancelada);
                reserva.cancelarReserva();
                actualizarEstadoHabitacion(reserva.getHabitacion());
                mostrarReservas();
                Refrescable.refrescarVentanas(this);
                Estilo.info(this, "Reserva cancelada correctamente.");

            } catch (SQLException e) {
                Estilo.error(this, "Error al cancelar la reserva: "
                        + e.getMessage());
            }
        }
    }

    // Formulario para crear o modificar una reserva
    private Reserva formularioReserva(Reserva existente) {

        if (clientes.isEmpty() || habitaciones.isEmpty()) {
            Estilo.aviso(this,"Debe haber clientes y habitaciones registrados.");
            return null;
        }

        // Selector de clientes
        JComboBox<String> comboClientes = new JComboBox<>();
        for (Cliente c : clientes) {
            comboClientes.addItem(c.getIdCliente() + " - " + c.mostrarInformacion());
        }

        // Selector de habitaciones
        JComboBox<String> comboHabitaciones = new JComboBox<>();
        for (Habitacion h : habitaciones) {
            comboHabitaciones.addItem("Habitación " + h.getNumero()
                    + " (" + h.getTipo() + ")");
        }

        // Selectores de fechas y número de huéspedes
        JSpinner selEntrada = Estilo.selectorFecha(LocalDate.now());
        JSpinner selSalida = Estilo.selectorFecha(LocalDate.now().plusDays(1));

        JTextField txtHuespedes = new JTextField(5);

        String titulo;

        // Cargar los datos si estamos modificando una reserva
        if (existente != null) {
            titulo = "Modificar reserva";
            comboClientes.setSelectedIndex(clientes.indexOf(existente.getCliente()));
            comboHabitaciones.setSelectedIndex( habitaciones.indexOf(existente.getHabitacion()));

            Estilo.ponerFecha(selEntrada, existente.getFechaEntrada());
            Estilo.ponerFecha( selSalida, existente.getFechaSalida());

            txtHuespedes.setText(String.valueOf(existente.getNumeroHuespedes()));

        } else {
            titulo = "Nueva reserva";
            txtHuespedes.setText("1");
        }

        // Crear el panel del formulario
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

        panel.add(new JLabel("Cliente:"));
        panel.add(comboClientes);

        panel.add(new JLabel("Habitación:"));
        panel.add(comboHabitaciones);

        panel.add(new JLabel("Entrada:"));
        panel.add(selEntrada);

        panel.add(new JLabel("Salida:"));
        panel.add(selSalida);

        panel.add(new JLabel("Número de huéspedes:"));
        panel.add(txtHuespedes);

        // Repetir el formulario hasta que los datos sean correctos
        while (true) {

            int opcion = JOptionPane.showConfirmDialog(
                    this, panel, titulo,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (opcion != JOptionPane.OK_OPTION) {
                return null;
            }

            try {

                Cliente cliente = clientes.get( comboClientes.getSelectedIndex());
                Habitacion habitacion = habitaciones.get(comboHabitaciones.getSelectedIndex());

                LocalDate entrada = Estilo.leerFecha(selEntrada);
                LocalDate salida = Estilo.leerFecha(selSalida);

                int huespedes = Integer.parseInt(txtHuespedes.getText().trim());

                validarDatosReserva(habitacion, entrada, salida, huespedes);

                int id;
                if (existente == null) {
                    id = obtenerSiguienteId();
                } else {
                    id = existente.getIdReserva();
                }

                Reserva nueva = new Reserva(
                        id, cliente, habitacion,
                        entrada, salida, huespedes);

                if (!comprobarDisponibilidad(nueva, existente, 0)) {
                    throw new IllegalArgumentException( "La habitación no está disponible "
                            + "para esas fechas.");
                }
                return nueva;

            } catch (NumberFormatException e) {
                Estilo.aviso(this, "El número de huéspedes debe ser un entero.");

            } catch (IllegalArgumentException e) {
                Estilo.error(this, e.getMessage());
            }
        }
    }

    // Realizar todas las validaciones de la reserva
    private void validarDatosReserva(Habitacion habitacion,
            LocalDate entrada, LocalDate salida, int huespedes) {

        validarFechas(entrada, salida);
        validarHuespedes(habitacion, huespedes);
        validarEstadoHabitacion(habitacion, entrada);
    }

    // Comprobar que las fechas sean correctas
    private void validarFechas(LocalDate entrada, LocalDate salida) {
        if (entrada.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException( "La entrada no puede ser anterior a hoy.");

        } else if (!salida.isAfter(entrada)) {
            throw new IllegalArgumentException( "La salida debe ser posterior a la entrada.");
        }
    }

    // Comprobar el número de huéspedes y la capacidad
    private void validarHuespedes(Habitacion habitacion,
            int huespedes) {

        int capacidad = habitacion.getTipo().getCapacidad();
        if (huespedes <= 0 || huespedes > 10) {
            throw new IllegalArgumentException("Introduce entre 1 y 10 huéspedes.");

        } else if (huespedes > capacidad) {
            throw new IllegalArgumentException(
                    "La habitación " + habitacion.getNumero()
                    + " es para " + capacidad
                    + " personas como máximo.");
        }
    }

    // Comprobar el estado de la habitación
    private void validarEstadoHabitacion(Habitacion habitacion,
            LocalDate entrada) {
        switch (habitacion.getEstado()) {
        case MANTENIMIENTO:
            throw new IllegalArgumentException( "La habitación está en mantenimiento.");

        case LIMPIEZA:
            if (entrada.equals(LocalDate.now())) {
                throw new IllegalArgumentException( "La habitación está en limpieza.");
            }
            break;

        default:
            break;
        }
    }

    // Método recursivo para comprobar la disponibilidad
    private boolean comprobarDisponibilidad(
            Reserva nueva, Reserva original, int posicion) {

        // Caso base: hemos recorrido todas las reservas
        if (posicion >= reservas.size()) {
            return true;
        }

        Reserva existente = reservas.get(posicion);
        if (existente != original
                && existente.getEstadoReserva() != EstadoReserva.FINALIZADA
                && nueva.seSolapaCon(existente)) {

            return false;
        }

        // Comprobar la siguiente reserva
        return comprobarDisponibilidad(
                nueva, original, posicion + 1);
    }

    // Actualizar el estado de la habitación según sus reservas
    private void actualizarEstadoHabitacion(Habitacion h) {
        if (h.getEstado() == EstadoHabitacion.MANTENIMIENTO
                || h.getEstado() == EstadoHabitacion.LIMPIEZA) {

            return;
        }

        boolean reservada = false;

        for (Reserva r : reservas) {
            if (r.getHabitacion() == h) {
                if (r.getEstadoReserva() == EstadoReserva.EN_CURSO) {
                    h.cambiarEstado(EstadoHabitacion.OCUPADA);
                    guardarEstado(h);
                    return;
                }

                if (r.getEstadoReserva() == EstadoReserva.CONFIRMADA
                        || r.getEstadoReserva() == EstadoReserva.PENDIENTE) {

                    reservada = true;
                }
            }
        }

        if (reservada) {
            h.cambiarEstado(EstadoHabitacion.RESERVADA);
        } else {
            h.cambiarEstado(EstadoHabitacion.DISPONIBLE);
        }

        guardarEstado(h);
    }

    // Guardar el estado de la habitación en la base de datos
    private void guardarEstado(Habitacion h) {

        try {
            HabitacionesDAO.guardarEstado(h);
        } catch (SQLException e) {
            Estilo.error(this,"No se ha podido guardar el estado de la habitación: "
                    + e.getMessage());
        }
    }

    // Solo se pueden modificar reservas pendientes o confirmadas
    private boolean sePuedeModificar(Reserva r) {

        return r.getEstadoReserva() == EstadoReserva.PENDIENTE || r.getEstadoReserva() == EstadoReserva.CONFIRMADA;
    }

    // Obtener el siguiente identificador
    private int obtenerSiguienteId() {

        int id = 1;
        for (Reserva r : reservas) {
            id = Math.max(id, r.getIdReserva() + 1);
        }
        return id;
    }

    // Obtener la reserva seleccionada en la tabla
    private Reserva obtenerReservaSeleccionada() {
        int fila = tablaReservas.getSelectedRow();
        if (fila == -1) {
            Estilo.aviso(this, "Selecciona primero una reserva.");
            return null;
        }

        int filaModelo = tablaReservas.convertRowIndexToModel(fila);
        int id = (int) modeloTabla.getValueAt(filaModelo, 0);
        for (Reserva r : reservas) {
            if (r.getIdReserva() == id) {
                return r;
            }
        }

        return null;
    }

    // Obtener el nombre de la habitación para mostrarlo en la tabla
    private String nombreHabitacion(Habitacion habitacion) {
        if (habitacion != null && habitaciones.contains(habitacion)) {
            return "Habitación " + habitacion.getNumero();
        }

        return "Habitación no encontrada";
    }
}