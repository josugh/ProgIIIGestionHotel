
package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import db.FacturaDAO;
import domain.ConsumoHabitacion;
import domain.EstadoReserva;
import domain.Factura;
import domain.Reserva;
import hilos.HiloDescuento;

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

    // Componentes para practicar los hilos
    private JProgressBar barraProgreso;
    private boolean calculando = false;

    // Crear la ventana y cargar las reservas que tienen factura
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
        if (calculando) {
            return;
        }

        Object seleccionada = cbReserva.getSelectedItem();
        cargarReservas();

        if (seleccionada != null) {
            cbReserva.setSelectedItem(seleccionada);
        }
    }

    // Crear las tablas y los botones
    private void crearVentana() {

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));

        panelPrincipal.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setContentPane(panelPrincipal);

        // Selector de reservas
        JPanel panelSuperior = new JPanel(new FlowLayout());

        cbReserva = new JComboBox<>();

        panelSuperior.add(new JLabel("Reserva:"));
        panelSuperior.add(cbReserva);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);

        // Panel con las tres tablas
        JPanel panelTablas = new JPanel(new GridLayout(3, 1, 10, 10));

        // TABLA 1: Datos de la reserva
        modeloReservas = new DefaultTableModel(
                new String[] {
                        "Reserva", "Cliente", "Habitación",
                        "Noches", "Precio/noche"
                }, 0) {

            private static final long serialVersionUID = 1L;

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

        // TABLA 2: Servicios extra
        modeloExtras = new DefaultTableModel(
                new String[] {
                        "Servicio", "Cantidad",
                        "Precio unitario", "Subtotal"
                }, 0) {

            private static final long serialVersionUID = 1L;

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

        // TABLA 3: Resumen de la factura
        modeloResumen = new DefaultTableModel(
                new String[] {"Concepto", "Importe"}, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                // Solo se puede cambiar el descuento
                return fila == 2 && columna == 1;
            }
        };

        tablaResumen = new JTable(modeloResumen);

        JScrollPane scrollResumen = new JScrollPane(tablaResumen);

        scrollResumen.setBorder(
                BorderFactory.createTitledBorder("Resumen de la factura"));

        panelTablas.add(scrollResumen);

        panelPrincipal.add(panelTablas, BorderLayout.CENTER);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnCalcular = new JButton("Calcular factura");
        btnGuardar = new JButton("Guardar factura");
        btnExportar = new JButton("Exportar TXT");
        btnPagada = new JButton("Marcar como pagada");

        panelBotones.add(btnCalcular);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnPagada);
        panelBotones.add(btnExportar);

        // Barra de progreso para el descuento
        barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setStringPainted(true);
        barraProgreso.setVisible(false);

        JPanel panelInferior = new JPanel(new BorderLayout(5, 5));

        panelInferior.add(barraProgreso, BorderLayout.NORTH);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);

        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        // Eventos de los botones
        ActionListener acciones = evento -> {

            Object origen = evento.getSource();

            if (origen == cbReserva) {
                mostrarFactura();

            } else if (origen == btnCalcular) {
                calcularFactura();

            } else if (origen == btnGuardar) {
                guardarFactura();

            } else if (origen == btnExportar) {
                exportarFactura();

            } else if (origen == btnPagada) {
                marcarPagada();
            }
        };

        cbReserva.addActionListener(acciones);
        btnCalcular.addActionListener(acciones);
        btnGuardar.addActionListener(acciones);
        btnExportar.addActionListener(acciones);
        btnPagada.addActionListener(acciones);
    }

    // Cargamos las reservas que tienen factura
    private void cargarReservas() {

        cbReserva.removeAllItems();

        for (Reserva r : reservas) {

            if (r.getFactura() == null
                    && r.getEstadoReserva() == EstadoReserva.FINALIZADA) {

                try {
                    FacturaDAO.insertarFactura(r.generarFactura());

                } catch (SQLException e) {
                    Estilo.error(this,
                            "No se ha podido guardar la factura: "
                            + e.getMessage());
                }
            }

            if (r.getFactura() != null) {
                cbReserva.addItem(r);
            }
        }

        mostrarFactura();
    }

    // Mostramos los datos de la reserva seleccionada
    private void mostrarFactura() {

        if (calculando) {
            return;
        }

        modeloReservas.setRowCount(0);
        modeloExtras.setRowCount(0);
        modeloResumen.setRowCount(0);

        barraProgreso.setVisible(false);
        barraProgreso.setValue(0);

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

        // Datos de la reserva
        modeloReservas.addRow(new Object[] {
                reserva.getIdReserva(),
                reserva.getCliente().mostrarInformacion(),
                reserva.getHabitacion().getNumero(),
                reserva.calcularNoches(),
                reserva.calcularNoches() > 0
                        ? Estilo.euros(factura.getImporteHabitacion()
                                / reserva.calcularNoches())
                        : "Sin noches"
        });

        // Servicios extra
        for (ConsumoHabitacion c : reserva.getConsumos()) {

            modeloExtras.addRow(new Object[] {
                    c.getServicio().getNombre(),
                    c.getCantidad(),
                    Estilo.euros(c.getServicio().getPrecio()),
                    Estilo.euros(c.calcularSubtotal())
            });
        }

        // Resumen de la factura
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

    // Calculamos el total con el descuento introducido
    private void calcularFactura() {

        if (calculando) {
            return;
        }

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

        // Solo usamos el hilo cuando hay descuento
        if (descuento > 0) {

            modeloResumen.setValueAt("Calculando...", 3, 1);
            calcularConHilo(total);

        } else {

            barraProgreso.setVisible(false);
            modeloResumen.setValueAt(Estilo.euros(total), 3, 1);
        }
    }

    // Utilizamos el hilo del paquete hilos
    private void calcularConHilo(double total) {

        calculando = true;

        barraProgreso.setValue(0);
        barraProgreso.setString("Calculando descuento...");
        barraProgreso.setVisible(true);

        // Desactivamos los controles mientras trabaja el hilo
        cbReserva.setEnabled(false);
        tablaResumen.setEnabled(false);

        btnCalcular.setEnabled(false);
        btnGuardar.setEnabled(false);
        btnPagada.setEnabled(false);
        btnExportar.setEnabled(false);

        HiloDescuento hilo = new HiloDescuento(
                barraProgreso,

                // Cuando termina el hilo
                () -> {
                    modeloResumen.setValueAt(
                            Estilo.euros(total), 3, 1);

                    barraProgreso.setValue(100);
                    barraProgreso.setString("Descuento aplicado");

                    terminarCalculo();
                },

                // Si el hilo se interrumpe
                () -> {
                    modeloResumen.setValueAt("No calculado", 3, 1);
                    barraProgreso.setString("Cálculo interrumpido");

                    terminarCalculo();
                }
        );

        hilo.start();
    }

    // Volvemos a activar los controles cuando termina el hilo
    private void terminarCalculo() {

        calculando = false;

        cbReserva.setEnabled(true);
        tablaResumen.setEnabled(true);

        Factura factura = obtenerFactura();

        boolean disponible = factura != null;

        btnCalcular.setEnabled(disponible);
        btnGuardar.setEnabled(disponible);
        btnExportar.setEnabled(disponible);
        btnPagada.setEnabled(disponible && !factura.isPagada());
    }

    // Guardamos el descuento de la factura en la base de datos
    private void guardarFactura() {

        Factura factura = obtenerFactura();

        if (factura == null) {
            return;
        }

        Double descuento = obtenerDescuento();

        if (descuento == null) {
            return;
        }

        double descuentoAnterior = factura.getDescuento();

        factura.aplicarDescuento(descuento);

        try {
            FacturaDAO.modificarFactura(factura);

        } catch (SQLException e) {

            factura.aplicarDescuento(descuentoAnterior);

            Estilo.error(this,
                    "No se ha podido guardar la factura: "
                    + e.getMessage());

            return;
        }

        mostrarFactura();

        Estilo.info(this, "Factura guardada correctamente.");
    }

    // Pedimos confirmacion antes de marcar una factura como pagada
    private void marcarPagada() {

        Factura factura = obtenerFactura();

        if (factura == null || factura.isPagada()) {
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Quieres marcar como pagada la factura "
                        + factura.getIdFactura() + "?",
                "Confirmar pago", JOptionPane.YES_NO_OPTION);

        // Si pulsamos No, no cambiamos nada
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        factura.setPagada(true);

        try {
            FacturaDAO.modificarFactura(factura);

        } catch (SQLException e) {

            factura.setPagada(false);

            Estilo.error(this,
                    "No se ha podido guardar el pago: "
                    + e.getMessage());

            return;
        }

        mostrarFactura();

        Estilo.info(this, "Factura marcada como pagada.");
    }

    // Exportamos la factura a un archivo TXT
    private void exportarFactura() {

        Factura factura = obtenerFactura();

        if (factura == null) {
            return;
        }

        JFileChooser selector = new JFileChooser();

        selector.setSelectedFile(
                new File("Factura_" + factura.getIdFactura() + ".txt"));

        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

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

    // Obtenemos la factura de la reserva seleccionada
    private Factura obtenerFactura() {

        Reserva reserva = (Reserva) cbReserva.getSelectedItem();

        if (reserva == null) {
            return null;
        }

        return reserva.getFactura();
    }

    // Comprobamos que el descuento introducido sea correcto
    private Double obtenerDescuento() {

        if (tablaResumen.isEditing()) {

            if (!tablaResumen.getCellEditor().stopCellEditing()) {
                return null;
            }
        }

        try {
            Object valor = modeloResumen.getValueAt(2, 1);

            String texto = "";

            if (valor != null) {
                texto = valor.toString().trim();
            }

            double descuento = Double.parseDouble(
                    texto.replace(",", "."));

            if (!Double.isFinite(descuento)
                    || descuento < 0 || descuento > 100) {

                throw new NumberFormatException();
            }

            return descuento;

        } catch (NumberFormatException e) {

            Estilo.aviso(this,
                    "El descuento debe estar entre 0 y 100.");

            return null;
        }
    }
}
