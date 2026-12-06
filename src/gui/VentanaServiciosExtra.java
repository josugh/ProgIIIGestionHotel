package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import domain.ConsumoHabitacion;
import domain.EstadoReserva;
import domain.Hotel;
import domain.Reserva;
import domain.ServicioHabitacion;

public class VentanaServiciosExtra extends JFrame {

    private static final long serialVersionUID = 1L;

    private List<Reserva> reservas;

    private JComboBox<Reserva> cbReserva;
    private JComboBox<ServicioHabitacion> cbServicio;

    private JSpinner spCantidad;

    private JLabel lblPrecio;
    private JLabel lblTotal;

    private JTable tablaServicios;
    private DefaultTableModel modeloServicios;

    public VentanaServiciosExtra() {
        this(new Hotel().getReservas());
    }

    public VentanaServiciosExtra(List<Reserva> reservas) {

        this.reservas = reservas;

        setTitle("Gestión Hotel - Servicios Extra");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        crearVentana();
        cargarReservas();
    }

    private void crearVentana() {

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));

        panelPrincipal.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setContentPane(panelPrincipal);

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1));

        JPanel panelReserva = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panelReserva.setBorder(
                BorderFactory.createTitledBorder("Datos de la reserva"));

        cbReserva = new JComboBox<>();

        panelReserva.add(new JLabel("Reserva:"));
        panelReserva.add(cbReserva);

        panelSuperior.add(panelReserva);

        // Servicios disponibles
        JPanel panelAnadir = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panelAnadir.setBorder(
                BorderFactory.createTitledBorder("Añadir servicio"));

        cbServicio = new JComboBox<>();

        cbServicio.addItem(new ServicioHabitacion(1, "Desayuno", 12.50));
        cbServicio.addItem(new ServicioHabitacion(2, "Aparcamiento", 15));
        cbServicio.addItem(new ServicioHabitacion(3, "Lavandería", 10));
        cbServicio.addItem(new ServicioHabitacion(4, "Minibar", 8));
        cbServicio.addItem(new ServicioHabitacion(5, "Spa", 25));

        spCantidad = new JSpinner(
                new SpinnerNumberModel(1, 1, 20, 1));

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

        // Tabla de servicios
        modeloServicios = new DefaultTableModel(
                new String[] {
                    "Servicio", "Cantidad", "Precio unitario", "Subtotal"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaServicios = new JTable(modeloServicios);

        JScrollPane scroll = new JScrollPane(tablaServicios);

        scroll.setBorder(
                BorderFactory.createTitledBorder("Servicios consumidos"));

        panelPrincipal.add(scroll, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout());

        lblTotal = new JLabel("Total servicios: 0,00 €");

        panelInferior.add(lblTotal, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnEliminar = new JButton("Eliminar servicio");
        JButton btnGuardar = new JButton("Guardar consumos");

        panelBotones.add(btnEliminar);
        panelBotones.add(btnGuardar);

        panelInferior.add(panelBotones, BorderLayout.SOUTH);

        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        cbReserva.addActionListener(e -> mostrarConsumos());
        cbServicio.addActionListener(e -> actualizarPrecio());
        btnAnadir.addActionListener(e -> anadirServicio());
        btnEliminar.addActionListener(e -> eliminarServicio());

        btnGuardar.addActionListener(e -> {

            Reserva r = (Reserva) cbReserva.getSelectedItem();

            if (r != null) {

                JOptionPane.showMessageDialog(this,
                        "Consumos guardados en la reserva.");
            }
        });

        actualizarPrecio();
    }

    private void cargarReservas() {

        cbReserva.removeAllItems();

        for (Reserva r : reservas) {

            if (r.getEstadoReserva() == EstadoReserva.EN_CURSO) {
                cbReserva.addItem(r);
            }
        }

        mostrarConsumos();
    }

    private void actualizarPrecio() {

        ServicioHabitacion servicio =
                (ServicioHabitacion) cbServicio.getSelectedItem();

        if (servicio != null) {

            lblPrecio.setText(formatoEuros(servicio.getPrecio()));
        }
    }

    private void mostrarConsumos() {

        modeloServicios.setRowCount(0);

        Reserva r = (Reserva) cbReserva.getSelectedItem();

        double total = 0;

        if (r != null) {

            for (ConsumoHabitacion c : r.getConsumos()) {

                modeloServicios.addRow(new Object[] {
                        c.getServicio().getNombre(),
                        c.getCantidad(),
                        formatoEuros(c.getServicio().getPrecio()),
                        formatoEuros(c.calcularSubtotal())
                });

                total += c.calcularSubtotal();
            }
        }

        lblTotal.setText("Total servicios: " + formatoEuros(total));
    }

    private void anadirServicio() {

        Reserva r = (Reserva) cbReserva.getSelectedItem();

        ServicioHabitacion servicio =
                (ServicioHabitacion) cbServicio.getSelectedItem();

        if (r == null || servicio == null
                || r.getEstadoReserva() != EstadoReserva.EN_CURSO) {

            JOptionPane.showMessageDialog(this,
                    "Selecciona una reserva en curso.");

            return;
        }

        int cantidad = (Integer) spCantidad.getValue();

        int id = 1;

        for (ConsumoHabitacion c : r.getConsumos()) {
            id = Math.max(id, c.getIdConsumo() + 1);
        }

        ConsumoHabitacion consumo = new ConsumoHabitacion(
                id, r, servicio, cantidad, LocalDate.now(), "");

        r.getConsumos().add(consumo);

        mostrarConsumos();

        spCantidad.setValue(1);
    }

    private void eliminarServicio() {

        Reserva r = (Reserva) cbReserva.getSelectedItem();

        int fila = tablaServicios.getSelectedRow();

        if (r == null || fila == -1
                || r.getEstadoReserva() != EstadoReserva.EN_CURSO) {

            JOptionPane.showMessageDialog(this,
                    "Selecciona un consumo de una reserva en curso.");

            return;
        }

        r.getConsumos().remove(fila);

        mostrarConsumos();
    }

    private String formatoEuros(double cantidad) {

        return String.format(
                Locale.forLanguageTag("es-ES"), "%.2f €", cantidad);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new VentanaServiciosExtra().setVisible(true));
    }
}