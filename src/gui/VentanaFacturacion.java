package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import db.FacturaDAO;
import domain.ConsumoHabitacion;
import domain.EstadoReserva;
import domain.Factura;
import domain.Reserva;

public class VentanaFacturacion extends JFrame implements Refrescable {

    private static final long serialVersionUID = 1L;

    private List<Reserva> reservas;

    private JComboBox<Reserva> cbReserva;

    private JTable tablaReservas;
    private JTable tablaExtras;
    private JTable tablaResumen;

    private DefaultTableModel modeloReservas;
    private DefaultTableModel modeloExtras;
    private DefaultTableModel modeloResumen;

    private JButton btnCalcular;
    private JButton btnGuardar;
    private JButton btnExportar;
    private JButton btnPagada;

    public VentanaFacturacion(List<Reserva> reservas) {

        this.reservas = reservas;

        setTitle("Gestión Hotel - Facturación");
        setSize(760, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        crearVentana();
        cargarReservas();
    }

    // Volver a cargar las facturas sin perder la reserva seleccionada
    @Override
    public void refrescar() {

        Object seleccionada = cbReserva.getSelectedItem();

        cargarReservas();

        if (seleccionada != null) {
            cbReserva.setSelectedItem(seleccionada);
        }
    }

    private void crearVentana() {

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));

        panelPrincipal.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setContentPane(panelPrincipal);

        // Selección de la reserva
        JPanel panelSuperior = new JPanel(new FlowLayout());

        cbReserva = new JComboBox<>();

        panelSuperior.add(new JLabel("Reserva:"));
        panelSuperior.add(cbReserva);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);

        JPanel panelTablas = new JPanel(new GridLayout(3, 1, 10, 10));

        // Tabla de reservas
        modeloReservas = new DefaultTableModel(
                new String[] {
                    "Reserva", "Cliente", "Habitación",
                    "Noches", "Precio/noche"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaReservas = new JTable(modeloReservas);

        JScrollPane scrollReservas = new JScrollPane(tablaReservas);

        scrollReservas.setBorder(
                BorderFactory.createTitledBorder("Datos de la reserva"));

        panelTablas.add(scrollReservas);

        // Tabla de servicios extra
        modeloExtras = new DefaultTableModel(
                new String[] {
                    "Servicio", "Cantidad", "Precio unitario", "Subtotal"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaExtras = new JTable(modeloExtras);

        JScrollPane scrollExtras = new JScrollPane(tablaExtras);

        scrollExtras.setBorder(
                BorderFactory.createTitledBorder("Servicios extra"));

        panelTablas.add(scrollExtras);

        // Resumen de la factura
        modeloResumen = new DefaultTableModel(
                new String[] {"Concepto", "Importe"}, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return fila == 2 && columna == 1;
            }
        };

        tablaResumen = new JTable(modeloResumen);

        JScrollPane scrollResumen = new JScrollPane(tablaResumen);

        scrollResumen.setBorder(
                BorderFactory.createTitledBorder("Resumen de la factura"));

        panelTablas.add(scrollResumen);

        panelPrincipal.add(panelTablas, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnCalcular = new JButton("Calcular factura");
        btnGuardar = new JButton("Guardar factura");
        btnExportar = new JButton("Exportar TXT");
        btnPagada = new JButton("Marcar como pagada");

        panelBotones.add(btnCalcular);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnPagada);
        panelBotones.add(btnExportar);

        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        cbReserva.addActionListener(e -> mostrarFactura());
        btnCalcular.addActionListener(e -> calcularFactura());
        btnGuardar.addActionListener(e -> guardarFactura());
        btnExportar.addActionListener(e -> exportarFactura());
        btnPagada.addActionListener(e -> marcarPagada());
    }

    private void cargarReservas() {

        cbReserva.removeAllItems();

        for (Reserva r : reservas) {

            // Las reservas finalizadas siempre tienen factura
            if (r.getFactura() == null
                    && r.getEstadoReserva() == EstadoReserva.FINALIZADA) {

                try {
                    FacturaDAO.insertarFactura(r.generarFactura());
                } catch (SQLException e) {
                    Estilo.error(this, "No se ha podido guardar la factura: " + e.getMessage());
                }
            }

            if (r.getFactura() != null) {
                cbReserva.addItem(r);
            }
        }

        mostrarFactura();
    }

    private Factura obtenerFactura() {

        Reserva reserva = (Reserva) cbReserva.getSelectedItem();

        if (reserva == null) {
            return null;
        }

        return reserva.getFactura();
    }

    private void mostrarFactura() {

        modeloReservas.setRowCount(0);
        modeloExtras.setRowCount(0);
        modeloResumen.setRowCount(0);

        Reserva reserva = (Reserva) cbReserva.getSelectedItem();

        Factura factura = obtenerFactura();

        boolean disponible = factura != null;

        btnCalcular.setEnabled(disponible);
        btnGuardar.setEnabled(disponible);
        btnExportar.setEnabled(disponible);
        btnPagada.setEnabled(disponible && !factura.isPagada());

        if (factura == null) {
            return;
        }

        modeloReservas.addRow(new Object[] {
                reserva.getIdReserva(),
                reserva.getCliente().mostrarInformacion(),
                reserva.getHabitacion().getNumero(),
                reserva.calcularNoches(),
                Estilo.euros(factura.getImporteHabitacion() / reserva.calcularNoches())
        });

        for (ConsumoHabitacion c : reserva.getConsumos()) {

            modeloExtras.addRow(new Object[] {
                    c.getServicio().getNombre(),
                    c.getCantidad(),
                    Estilo.euros(c.getServicio().getPrecio()),
                    Estilo.euros(c.calcularSubtotal())
            });
        }

        modeloResumen.addRow(new Object[] {
                "Habitación",
                Estilo.euros(factura.getImporteHabitacion())
        });

        modeloResumen.addRow(new Object[] {
                "Servicios extra",
                Estilo.euros(factura.getImporteExtras())
        });

        modeloResumen.addRow(new Object[] {
                "Descuento (%)",
                factura.getDescuento()
        });

        modeloResumen.addRow(new Object[] {
                "TOTAL",
                Estilo.euros(factura.getTotal())
        });

        modeloResumen.addRow(new Object[] {
                "Pagada",
                factura.isPagada() ? "Sí" : "No"
        });
    }

    private Double obtenerDescuento() {

        if (tablaResumen.isEditing()) {

            if (!tablaResumen.getCellEditor().stopCellEditing()) {
                return null;
            }
        }

        try {

            double descuento = Double.parseDouble(
                    modeloResumen.getValueAt(2, 1)
                    .toString().replace(",", "."));

            if (!Double.isFinite(descuento)
                    || descuento < 0 || descuento > 100) {

                throw new NumberFormatException();
            }

            return descuento;

        } catch (NumberFormatException e) {

            Estilo.aviso(this, "El descuento debe estar entre 0 y 100.");

            return null;
        }
    }

    private void calcularFactura() {

        Factura factura = obtenerFactura();

        if (factura == null) {
            return;
        }

        Double descuento = obtenerDescuento();

        if (descuento == null) {
            return;
        }

        double subtotal = factura.getImporteHabitacion()
                + factura.getImporteExtras();

        double total = subtotal - subtotal * descuento / 100;

        modeloResumen.setValueAt(Estilo.euros(total), 3, 1);
    }

    private void guardarFactura() {

        Factura factura = obtenerFactura();

        if (factura == null) {
            return;
        }

        Double descuento = obtenerDescuento();

        if (descuento == null) {
            return;
        }

        factura.aplicarDescuento(descuento);

        try {

            FacturaDAO.modificarFactura(factura);

        } catch (SQLException e) {

            Estilo.error(this, "No se ha podido guardar la factura: " + e.getMessage());
            return;
        }

        mostrarFactura();

        Estilo.info(this, "Factura guardada correctamente.");
    }

    // Marcar la factura seleccionada como pagada
    private void marcarPagada() {

        Factura factura = obtenerFactura();

        if (factura == null || factura.isPagada()) {
            return;
        }

        factura.setPagada(true);

        try {

            FacturaDAO.modificarFactura(factura);

        } catch (SQLException e) {

            factura.setPagada(false);
            Estilo.error(this, "No se ha podido guardar el pago: " + e.getMessage());
            return;
        }

        mostrarFactura();

        Estilo.info(this, "Factura marcada como pagada.");
    }

    private void exportarFactura() {

        Factura factura = obtenerFactura();

        if (factura == null) {
            return;
        }

        JFileChooser selector = new JFileChooser();

        selector.setSelectedFile(new java.io.File(
                "Factura_" + factura.getIdFactura() + ".txt"));

        if (selector.showSaveDialog(this)
                == JFileChooser.APPROVE_OPTION) {

            try (FileWriter escritor =
                    new FileWriter(selector.getSelectedFile())) {

                Reserva r = factura.getReserva();

                escritor.write(factura.generarTextoFactura());

                escritor.write("\nCliente: "
                        + r.getCliente().mostrarInformacion());

                escritor.write("\nHabitación: "
                        + r.getHabitacion().getNumero());

                escritor.write("\nEntrada: " + r.getFechaEntrada());
                escritor.write("\nSalida: " + r.getFechaSalida());
                escritor.write("\nNoches: " + r.calcularNoches());

                for (ConsumoHabitacion c : r.getConsumos()) {
                    escritor.write("\n" + c.toString());
                }

                Estilo.info(this, "Factura exportada correctamente.");

            } catch (IOException e) {

                Estilo.error(this, "Error al exportar la factura.");
            }
        }
    }
}