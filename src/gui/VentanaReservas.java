package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import db.ReservaDAO;

import domain.Cliente;
import domain.EstadoHabitacion;
import domain.EstadoReserva;
import domain.Habitacion;
import domain.Hotel;
import domain.Reserva;

public class VentanaReservas extends JFrame {

    private static final long serialVersionUID = 1L;

    private List<Cliente> clientes;
    private List<Habitacion> habitaciones;
    private List<Reserva> reservas;

    private JTable tablaReservas;
    private DefaultTableModel modeloTabla;
    private TableRowSorter<DefaultTableModel> ordenador;

    private JTextField txtBuscar;

    public VentanaReservas(List<Cliente> clientes,
                           List<Habitacion> habitaciones,
                           List<Reserva> reservas) {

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

    public VentanaReservas() {
        this(new Hotel());
    }

    private VentanaReservas(Hotel hotel) {
        this(hotel.getClientes(), hotel.getHabitaciones(),
                hotel.getReservas());
    }

    private void inicializarComponentes() {

        setLayout(new BorderLayout());

        String[] columnas = {
                "ID", "Cliente", "Habitación",
                "Entrada", "Salida", "Huéspedes",
                "Noches", "Estado"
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
        tablaReservas.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        ordenador = new TableRowSorter<>(modeloTabla);
        tablaReservas.setRowSorter(ordenador);

        add(new JScrollPane(tablaReservas), BorderLayout.CENTER);

        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout());

        txtBuscar = new JTextField(20);

        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrarTodos = new JButton("Mostrar todos");

        panelBusqueda.add(new JLabel("Buscar reserva:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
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

        btnCrear.addActionListener(e -> crearReserva());
        btnModificar.addActionListener(e -> modificarReserva());
        btnCancelar.addActionListener(e -> cancelarReserva());
        btnBuscar.addActionListener(e -> buscarReserva());

        btnMostrarTodos.addActionListener(e -> {
            txtBuscar.setText("");
            ordenador.setRowFilter(null);
        });

        txtBuscar.addActionListener(e -> buscarReserva());

        tablaReservas.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                if (e.getClickCount() == 2) {
                    modificarReserva();
                }
            }
        });

        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowActivated(java.awt.event.WindowEvent e) {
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

    private String nombreHabitacion(Habitacion habitacion) {

        if (habitacion != null && habitaciones.contains(habitacion)) {
            return "Habitación " + habitacion.getNumero();
        }

        return "Habitación no encontrada";
    }

    // Formulario para crear o modificar una reserva
    private Reserva formularioReserva(Reserva existente) {

        if (clientes.isEmpty() || habitaciones.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Debe haber clientes y habitaciones registrados.");

            return null;
        }

        JComboBox<String> comboClientes = new JComboBox<>();

        for (Cliente c : clientes) {

            comboClientes.addItem(
                    c.getIdCliente() + " - " + c.mostrarInformacion());
        }

        JComboBox<String> comboHabitaciones = new JComboBox<>();

        for (Habitacion h : habitaciones) {

            comboHabitaciones.addItem(
                    "Habitación " + h.getNumero()
                    + " (" + h.getTipo() + ")");
        }

        JTextField txtEntrada = new JTextField(10);
        JTextField txtSalida = new JTextField(10);
        JTextField txtHuespedes = new JTextField(5);

        if (existente != null) {

            comboClientes.setSelectedIndex(
                    clientes.indexOf(existente.getCliente()));

            comboHabitaciones.setSelectedIndex(
                    habitaciones.indexOf(existente.getHabitacion()));

            txtEntrada.setText(existente.getFechaEntrada().toString());
            txtSalida.setText(existente.getFechaSalida().toString());

            txtHuespedes.setText(
                    String.valueOf(existente.getNumeroHuespedes()));

        } else {

            txtEntrada.setText(LocalDate.now().toString());
            txtSalida.setText(LocalDate.now().plusDays(1).toString());
            txtHuespedes.setText("1");
        }

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

        panel.add(new JLabel("Cliente:"));
        panel.add(comboClientes);

        panel.add(new JLabel("Habitación:"));
        panel.add(comboHabitaciones);

        panel.add(new JLabel("Entrada (AAAA-MM-DD):"));
        panel.add(txtEntrada);

        panel.add(new JLabel("Salida (AAAA-MM-DD):"));
        panel.add(txtSalida);

        panel.add(new JLabel("Número de huéspedes:"));
        panel.add(txtHuespedes);

        while (true) {

            int opcion = JOptionPane.showConfirmDialog(this, panel,
                    existente == null
                            ? "Nueva reserva" : "Modificar reserva",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (opcion != JOptionPane.OK_OPTION) {
                return null;
            }

            try {

                Cliente cliente = clientes.get(
                        comboClientes.getSelectedIndex());

                Habitacion habitacion = habitaciones.get(
                        comboHabitaciones.getSelectedIndex());

                LocalDate entrada =
                        LocalDate.parse(txtEntrada.getText().trim());

                LocalDate salida =
                        LocalDate.parse(txtSalida.getText().trim());

                int huespedes =
                        Integer.parseInt(txtHuespedes.getText().trim());

                if (entrada.isBefore(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "La entrada no puede ser anterior a hoy.");
                }

                if (!salida.isAfter(entrada)) {
                    throw new IllegalArgumentException(
                            "La salida debe ser posterior a la entrada.");
                }

                if (huespedes <= 0 || huespedes > 10) {
                    throw new IllegalArgumentException(
                            "Introduce entre 1 y 10 huéspedes.");
                }

                if (habitacion.getEstado()
                        == EstadoHabitacion.MANTENIMIENTO) {

                    throw new IllegalArgumentException(
                            "La habitación está en mantenimiento.");
                }

                if (habitacion.getEstado() == EstadoHabitacion.LIMPIEZA
                        && entrada.equals(LocalDate.now())) {

                    throw new IllegalArgumentException(
                            "La habitación está en limpieza.");
                }

                int id = existente == null
                        ? obtenerSiguienteId()
                        : existente.getIdReserva();

                Reserva nueva = new Reserva(id, cliente, habitacion,
                        entrada, salida, huespedes);

                if (!comprobarDisponibilidad(nueva, existente, 0)) {

                    throw new IllegalArgumentException(
                            "La habitación no está disponible "
                            + "para esas fechas.");
                }

                return nueva;

            } catch (DateTimeParseException e) {

                JOptionPane.showMessageDialog(this,
                        "Introduce las fechas con formato AAAA-MM-DD.");

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(this,
                        "El número de huéspedes debe ser un entero.");

            } catch (IllegalArgumentException e) {

                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Obtener el siguiente identificador
    private int obtenerSiguienteId() {

        int id = 1;

        for (Reserva r : reservas) {
            id = Math.max(id, r.getIdReserva() + 1);
        }

        return id;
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

            JOptionPane.showMessageDialog(this,
                    "Reserva creada correctamente.");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error al guardar la reserva: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Modificar una reserva y actualizar la base de datos
    public void modificarReserva() {

        Reserva original = obtenerReservaSeleccionada();

        if (original == null) {
            return;
        }

        // Solo se modifican reservas pendientes o confirmadas
        if (!sePuedeModificar(original)) {

            JOptionPane.showMessageDialog(this,
                    "No se puede modificar una reserva "
                    + "cancelada, finalizada o en curso.");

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
                    nueva.getFechaEntrada(), nueva.getFechaSalida());

            original.setNumeroHuespedes(nueva.getNumeroHuespedes());

            actualizarEstadoHabitacion(anterior);
            actualizarEstadoHabitacion(original.getHabitacion());

            mostrarReservas();

            JOptionPane.showMessageDialog(this,
                    "Reserva modificada correctamente.");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error al modificar la reserva: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Cancelar una reserva y guardar su nuevo estado
    public void cancelarReserva() {

        Reserva reserva = obtenerReservaSeleccionada();

        if (reserva == null) {
            return;
        }

        if (!sePuedeModificar(reserva)) {

            JOptionPane.showMessageDialog(this,
                    "Esta reserva no se puede cancelar.");

            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Quieres cancelar la reserva "
                + reserva.getIdReserva() + "?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION
                && sePuedeModificar(reserva)) {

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

                JOptionPane.showMessageDialog(this,
                        "Reserva cancelada correctamente.");

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(this,
                        "Error al cancelar la reserva: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Comprobar si una reserva se puede modificar
    private boolean sePuedeModificar(Reserva r) {

        return r.getEstadoReserva() == EstadoReserva.PENDIENTE
                || r.getEstadoReserva() == EstadoReserva.CONFIRMADA;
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

        // Llamada recursiva
        return comprobarDisponibilidad(
                nueva, original, posicion + 1);
    }

    // Actualizar el estado según las reservas asociadas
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
    }

    // Buscar una reserva
    public void buscarReserva() {

        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {

            ordenador.setRowFilter(null);

        } else {

            ordenador.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(texto),
                    0, 1, 2, 3, 4, 7));
        }
    }

    // Obtener la reserva seleccionada en la tabla
    private Reserva obtenerReservaSeleccionada() {

        int fila = tablaReservas.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(this,
                    "Selecciona primero una reserva.");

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

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new VentanaReservas().setVisible(true));
    }
}