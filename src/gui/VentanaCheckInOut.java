package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.*;

import domain.EstadoHabitacion;
import domain.EstadoReserva;
import domain.Factura;
import domain.Habitacion;
import domain.Hotel;
import domain.Reserva;

public class VentanaCheckInOut extends JFrame {

    private static final long serialVersionUID = 1L;

    private List<Reserva> reservas;

    private JComboBox<Reserva> cbReservaEntrada;
    private JTextField txtClienteEntrada;
    private JTextField txtHabitacionEntrada;
    private JTextField txtFechaEntrada;
    private JSpinner spHuespedes;

    private JComboBox<Reserva> cbReservaSalida;
    private JTextField txtClienteSalida;
    private JTextField txtHabitacionSalida;
    private JTextField txtFechaSalida;

    public VentanaCheckInOut() {
        this(new Hotel().getReservas());
    }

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

    private JPanel crearPanelCheckIn() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel formulario = new JPanel(new GridLayout(5, 2, 5, 5));

        cbReservaEntrada = new JComboBox<>();
        txtClienteEntrada = new JTextField();
        txtHabitacionEntrada = new JTextField();
        txtFechaEntrada = new JTextField();

        txtClienteEntrada.setEditable(false);
        txtHabitacionEntrada.setEditable(false);

        spHuespedes = new JSpinner(
                new SpinnerNumberModel(1, 1, 10, 1));

        formulario.add(new JLabel("Reserva:"));
        formulario.add(cbReservaEntrada);

        formulario.add(new JLabel("Cliente:"));
        formulario.add(txtClienteEntrada);

        formulario.add(new JLabel("Habitación:"));
        formulario.add(txtHabitacionEntrada);

        formulario.add(new JLabel("Fecha entrada:"));
        formulario.add(txtFechaEntrada);

        formulario.add(new JLabel("Huéspedes:"));
        formulario.add(spHuespedes);

        panel.add(formulario, BorderLayout.CENTER);

        JButton btnConfirmar = new JButton("Confirmar check-in");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        panelBotones.add(btnConfirmar);

        panel.add(panelBotones, BorderLayout.SOUTH);

        cbReservaEntrada.addActionListener(e -> mostrarDatos(true));
        btnConfirmar.addActionListener(e -> confirmarCheckIn());

        return panel;
    }

    private JPanel crearPanelCheckOut() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel formulario = new JPanel(new GridLayout(4, 2, 5, 5));

        cbReservaSalida = new JComboBox<>();
        txtClienteSalida = new JTextField();
        txtHabitacionSalida = new JTextField();
        txtFechaSalida = new JTextField();

        txtClienteSalida.setEditable(false);
        txtHabitacionSalida.setEditable(false);

        formulario.add(new JLabel("Reserva:"));
        formulario.add(cbReservaSalida);

        formulario.add(new JLabel("Cliente:"));
        formulario.add(txtClienteSalida);

        formulario.add(new JLabel("Habitación:"));
        formulario.add(txtHabitacionSalida);

        formulario.add(new JLabel("Fecha salida:"));
        formulario.add(txtFechaSalida);

        panel.add(formulario, BorderLayout.CENTER);

        JButton btnConfirmar = new JButton("Confirmar check-out");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        panelBotones.add(btnConfirmar);

        panel.add(panelBotones, BorderLayout.SOUTH);

        cbReservaSalida.addActionListener(e -> mostrarDatos(false));
        btnConfirmar.addActionListener(e -> confirmarCheckOut());

        return panel;
    }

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

    private void mostrarDatos(boolean entrada) {

        Reserva r = (Reserva) (entrada
                ? cbReservaEntrada : cbReservaSalida).getSelectedItem();

        if (entrada) {

            txtClienteEntrada.setText(r == null ? ""
                    : r.getCliente().mostrarInformacion());

            txtHabitacionEntrada.setText(r == null ? ""
                    : r.getHabitacion().toString());

            txtFechaEntrada.setText(r == null ? ""
                    : r.getFechaEntrada().toString());

            spHuespedes.setValue(r == null ? 1
                    : r.getNumeroHuespedes());

        } else {

            txtClienteSalida.setText(r == null ? ""
                    : r.getCliente().mostrarInformacion());

            txtHabitacionSalida.setText(r == null ? ""
                    : r.getHabitacion().toString());

            txtFechaSalida.setText(r == null ? ""
                    : r.getFechaSalida().toString());
        }
    }

    private void confirmarCheckIn() {

        Reserva r = (Reserva) cbReservaEntrada.getSelectedItem();

        if (r == null
                || r.getEstadoReserva() != EstadoReserva.CONFIRMADA) {

            JOptionPane.showMessageDialog(this,
                    "Selecciona una reserva confirmada.");

            cargarReservas();

            return;
        }

        Habitacion h = r.getHabitacion();

        if (h.getEstado() != EstadoHabitacion.DISPONIBLE
                && h.getEstado() != EstadoHabitacion.RESERVADA) {

            JOptionPane.showMessageDialog(this,
                    "La habitación no está disponible.");

            return;
        }

        try {

            LocalDate fecha =
                    LocalDate.parse(txtFechaEntrada.getText().trim());

            if (!r.getFechaSalida().isAfter(fecha)) {

                JOptionPane.showMessageDialog(this,
                        "La entrada debe ser anterior a la salida.");

                return;
            }

            if (!comprobarFechas(r, fecha, r.getFechaSalida())) {
                return;
            }

            r.modificarFechas(fecha, r.getFechaSalida());

            r.setNumeroHuespedes((Integer) spHuespedes.getValue());

            r.setEstadoReserva(EstadoReserva.EN_CURSO);

            h.cambiarEstado(EstadoHabitacion.OCUPADA);

            JOptionPane.showMessageDialog(this,
                    "Check-in realizado correctamente.");

            cargarReservas();

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(this,
                    "Introduce una fecha válida (AAAA-MM-DD).");
        }
    }

    private void confirmarCheckOut() {

        Reserva r = (Reserva) cbReservaSalida.getSelectedItem();

        if (r == null
                || r.getEstadoReserva() != EstadoReserva.EN_CURSO) {

            JOptionPane.showMessageDialog(this,
                    "Selecciona una reserva en curso.");

            cargarReservas();

            return;
        }

        try {

            LocalDate fecha =
                    LocalDate.parse(txtFechaSalida.getText().trim());

            if (!fecha.isAfter(r.getFechaEntrada())) {

                JOptionPane.showMessageDialog(this,
                        "La salida debe ser posterior a la entrada.");

                return;
            }

            if (!comprobarFechas(r, r.getFechaEntrada(), fecha)) {
                return;
            }

            r.modificarFechas(r.getFechaEntrada(), fecha);

            Habitacion h = r.getHabitacion();

            r.setEstadoReserva(EstadoReserva.FINALIZADA);

            // Generar la factura de la reserva
            Factura factura = r.generarFactura();

            h.cambiarEstado(EstadoHabitacion.LIMPIEZA);

    		PanelHabitaciones.iniciarLimpieza(h, reservas);

            JOptionPane.showMessageDialog(this,
                    "Check-out realizado correctamente."
                    + "\nNoches: " + r.calcularNoches()
                    + "\nTotal factura: " + factura.getTotal() + " €");

            cargarReservas();

            // Abrir facturación después del check-out
            new VentanaFacturacion(reservas).setVisible(true);

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(this,
                    "Introduce una fecha válida (AAAA-MM-DD).");
        }
    }

    private boolean comprobarFechas(Reserva original,
            LocalDate entrada, LocalDate salida) {

        Reserva temporal = new Reserva(
                original.getIdReserva(),
                original.getCliente(),
                original.getHabitacion(),
                entrada, salida,
                original.getNumeroHuespedes());

        for (Reserva r : reservas) {

            if (r != original
                    && r.getEstadoReserva() != EstadoReserva.FINALIZADA
                    && temporal.seSolapaCon(r)) {

                JOptionPane.showMessageDialog(this,
                        "Las fechas coinciden con otra reserva.");

                return false;
            }
        }

        return true;
    }

    // Hilo que simula la limpieza de la habitación
    private void iniciarLimpieza(Habitacion h) {

        Thread hilo = new Thread(() -> {

            try {

                Thread.sleep(10000);

            } catch (InterruptedException e) {
                return;
            }

            SwingUtilities.invokeLater(() -> {

                if (h.getEstado() != EstadoHabitacion.LIMPIEZA) {
                    return;
                }

                boolean reservada = false;

                for (Reserva r : reservas) {

                    if (r.getHabitacion() == h
                            && (r.getEstadoReserva() == EstadoReserva.CONFIRMADA
                            || r.getEstadoReserva() == EstadoReserva.PENDIENTE)) {

                        reservada = true;
                    }
                }

                if (reservada) {

                    h.cambiarEstado(EstadoHabitacion.RESERVADA);

                } else {

                    h.cambiarEstado(EstadoHabitacion.DISPONIBLE);
                }
            });
        });

        hilo.setDaemon(true);
        hilo.start();
    }
}