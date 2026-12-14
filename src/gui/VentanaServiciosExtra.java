
package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import db.ConsumoDAO;
import domain.ConsumoHabitacion;
import domain.EstadoReserva;
import domain.Reserva;
import domain.ServicioHabitacion;

public class VentanaServiciosExtra extends JFrame implements Refrescable {

    private static final long serialVersionUID = 1L;

    private List<Reserva> reservas;
    private List<ServicioHabitacion> servicios;

    private JComboBox<Reserva> cbReserva;
    private JComboBox<ServicioHabitacion> cbServicio;
    private JSpinner spCantidad;
    private JLabel lblPrecio;
    private JLabel lblTotal;

    private JTable tablaServicios;
    private DefaultTableModel modeloServicios;
    private JButton btnAnadir;
    private JButton btnEliminar;

    // Constructor de la ventana
    public VentanaServiciosExtra(List<Reserva> reservas, List<ServicioHabitacion> servicios) {
        this.reservas = reservas;
        this.servicios = servicios;

        setTitle("Gestion Hotel - Servicios extra");
        setSize(780, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        crearVentana();
        cargarReservas();
    }

    // Actualizar las reservas cuando otra ventana hace algun cambio
    @Override
    public void refrescar() {
        Reserva seleccionada = (Reserva) cbReserva.getSelectedItem();
        cargarReservas();

        if (seleccionada != null) {
            for (int i = 0; i < cbReserva.getItemCount(); i++) {
                Reserva r = cbReserva.getItemAt(i);
                if (r.getIdReserva() == seleccionada.getIdReserva()) {
                    cbReserva.setSelectedIndex(i);
                    break;
                }
            }
        }
        mostrarConsumos();
    }

    // Crear los paneles, la tabla y los botones
    private void crearVentana() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(panelPrincipal);

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel panelReserva = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelReserva.setBorder(BorderFactory.createTitledBorder("Datos de la reserva"));
        cbReserva = new JComboBox<>();
        panelReserva.add(new JLabel("Reserva:"));
        panelReserva.add(cbReserva);
        panelSuperior.add(panelReserva);

        JPanel panelAnadir = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAnadir.setBorder(BorderFactory.createTitledBorder("Anadir servicio"));

        cbServicio = new JComboBox<>();
        for (ServicioHabitacion s : servicios) {
            cbServicio.addItem(s);
        }

        spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        lblPrecio = new JLabel("Subtotal: 0,00 €");
        btnAnadir = new JButton("Anadir servicio");

        panelAnadir.add(new JLabel("Servicio:"));
        panelAnadir.add(cbServicio);
        panelAnadir.add(new JLabel("Cantidad:"));
        panelAnadir.add(spCantidad);
        panelAnadir.add(lblPrecio);
        panelAnadir.add(btnAnadir);

        panelSuperior.add(panelAnadir);
        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);

        // Tabla con los consumos de la reserva seleccionada
        String[] columnas = {"Servicio", "Cantidad", "Precio unitario", "Subtotal"};
        modeloServicios = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaServicios = new JTable(modeloServicios);
        JScrollPane scroll = new JScrollPane(tablaServicios);
        scroll.setBorder(BorderFactory.createTitledBorder("Servicios consumidos"));
        panelPrincipal.add(scroll, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout());
        lblTotal = new JLabel("Total servicios: 0,00 €");
        panelInferior.add(lblTotal, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnEliminar = new JButton("Eliminar servicio");
        panelBotones.add(btnEliminar);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        // Eventos de la ventana
        ActionListener acciones = evento -> {
            Object origen = evento.getSource();

            if (origen == cbReserva) {
                mostrarConsumos();

            } else if (origen == cbServicio) {
                actualizarPrecio();

            } else if (origen == btnAnadir) {
                anadirServicio();

            } else if (origen == btnEliminar) {
                eliminarServicio();
            }
        };

        cbReserva.addActionListener(acciones);
        cbServicio.addActionListener(acciones);
        btnAnadir.addActionListener(acciones);
        btnEliminar.addActionListener(acciones);

        spCantidad.addChangeListener(evento -> {
            if (evento.getSource() == spCantidad) {
                actualizarPrecio();
            }
        });

        actualizarPrecio();
    }

    // Solo mostramos las reservas que estan en curso
    private void cargarReservas() {
        cbReserva.removeAllItems();

        for (Reserva r : reservas) {
            if (r.getEstadoReserva() == EstadoReserva.EN_CURSO) {
                cbReserva.addItem(r);
            }
        }

        mostrarConsumos();
    }

    // Mostrar los consumos de la reserva y calcular su total
    private void mostrarConsumos() {
        modeloServicios.setRowCount(0);

        Reserva reserva = (Reserva) cbReserva.getSelectedItem();
        double total = 0;

        if (reserva != null) {
            for (ConsumoHabitacion c : reserva.getConsumos()) {
                modeloServicios.addRow(new Object[] {
                        c.getServicio().getNombre(),
                        c.getCantidad(),
                        Estilo.euros(c.getServicio().getPrecio()),
                        Estilo.euros(c.calcularSubtotal())
                });

                total += c.calcularSubtotal();
            }
        }

        lblTotal.setText("Total servicios: " + Estilo.euros(total));

        btnAnadir.setEnabled(reserva != null && cbServicio.getSelectedItem() != null);
        btnEliminar.setEnabled(reserva != null);
    }

    // Actualizar el subtotal segun el servicio y la cantidad
    private void actualizarPrecio() {
        ServicioHabitacion servicio = (ServicioHabitacion) cbServicio.getSelectedItem();

        if (servicio == null) {
            lblPrecio.setText("Subtotal: 0,00 €");
            return;
        }

        int cantidad = (Integer) spCantidad.getValue();
        double subtotal = servicio.getPrecio() * cantidad;

        lblPrecio.setText("Subtotal: " + Estilo.euros(subtotal));
    }

    // Guardar un servicio extra en SQLite y en la reserva
    private void anadirServicio() {
        Reserva reserva = (Reserva) cbReserva.getSelectedItem();
        ServicioHabitacion servicio = (ServicioHabitacion) cbServicio.getSelectedItem();

        if (reserva == null || reserva.getEstadoReserva() != EstadoReserva.EN_CURSO) {
            Estilo.aviso(this, "Selecciona una reserva en curso.");
            return;
        }

        if (servicio == null) {
            Estilo.aviso(this, "Selecciona un servicio.");
            return;
        }

        int cantidad = (Integer) spCantidad.getValue();

        ConsumoHabitacion consumo = new ConsumoHabitacion(
                0, reserva, servicio, cantidad, LocalDate.now(), "");

        try {
            ConsumoDAO.insertarConsumo(consumo);

        } catch (SQLException e) {
            Estilo.error(this, "No se ha podido guardar el consumo: " + e.getMessage());
            return;
        }

        reserva.getConsumos().add(consumo);

        mostrarConsumos();
        spCantidad.setValue(1);

        Refrescable.refrescarVentanas(this);
    }

    // Eliminar un consumo de SQLite y de la reserva
    private void eliminarServicio() {
        Reserva reserva = (Reserva) cbReserva.getSelectedItem();
        int fila = tablaServicios.getSelectedRow();

        if (reserva == null || reserva.getEstadoReserva() != EstadoReserva.EN_CURSO) {
            Estilo.aviso(this, "Selecciona una reserva en curso.");
            return;
        }

        if (fila == -1) {
            Estilo.aviso(this, "Selecciona el servicio que quieres eliminar.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Quieres eliminar el servicio seleccionado?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        ConsumoHabitacion consumo = reserva.getConsumos().get(fila);

        try {
            ConsumoDAO.eliminarConsumo(consumo.getIdConsumo());

        } catch (SQLException e) {
            Estilo.error(this, "No se ha podido eliminar el consumo: " + e.getMessage());
            return;
        }

        reserva.getConsumos().remove(fila);

        mostrarConsumos();

        Refrescable.refrescarVentanas(this);
    }
}
