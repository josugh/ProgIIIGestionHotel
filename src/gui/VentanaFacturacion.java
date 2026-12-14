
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

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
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
    private JLabel lblEstado;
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
    private boolean cargandoReservas = false;
    private boolean refrescoPendiente = false;

    // Crear la ventana y cargar reservas en curso y finalizadas
    public VentanaFacturacion(List<Reserva> reservas) {
        this.reservas = reservas;
        setTitle("Gestión de Facturación");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        crearVentana();
        cargarReservas();
    }

    // Actualizar los datos cuando se añaden consumos o se hace un check-out
    @Override
    public void refrescar() {
        if (calculando) {
            refrescoPendiente = true;
            return;
        }
        cargarReservas();
    }

    // Crear las tablas, el selector de reservas y los botones
    private void crearVentana() {
        setLayout(new BorderLayout());

        // Arriba elegimos la reserva
        JPanel panelSuperior = new JPanel(new FlowLayout());
        cbReserva = new JComboBox<>();
        lblEstado = new JLabel("");
        panelSuperior.add(new JLabel("Reserva:"));
        panelSuperior.add(cbReserva);
        panelSuperior.add(lblEstado);
        add(panelSuperior, BorderLayout.NORTH);

        // Ponemos las tres tablas una debajo de otra
        JPanel panelTablas = new JPanel(new GridLayout(3, 1, 5, 5));

        // Tabla de datos de la reserva
        String[] columnasReserva = {"Reserva", "Cliente", "Habitación", "Noches", "Precio/noche"};
        modeloReservas = new DefaultTableModel(columnasReserva, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaReservas = new JTable(modeloReservas);
        tablaReservas.setRowHeight(25);
        tablaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelReserva = new JPanel(new BorderLayout());
        panelReserva.add(new JLabel("Datos de la reserva"), BorderLayout.NORTH);
        panelReserva.add(new JScrollPane(tablaReservas), BorderLayout.CENTER);
        panelTablas.add(panelReserva);

        // Tabla de servicios consumidos
        String[] columnasExtras = {"Servicio", "Cantidad", "Precio unitario", "Subtotal"};
        modeloExtras = new DefaultTableModel(columnasExtras, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaExtras = new JTable(modeloExtras);
        tablaExtras.setRowHeight(25);
        tablaExtras.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelExtras = new JPanel(new BorderLayout());
        panelExtras.add(new JLabel("Servicios extra"), BorderLayout.NORTH);
        panelExtras.add(new JScrollPane(tablaExtras), BorderLayout.CENTER);
        panelTablas.add(panelExtras);

        // Tabla con el resumen de la factura
        String[] columnasResumen = {"Concepto", "Importe"};
        modeloResumen = new DefaultTableModel(columnasResumen, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                Factura factura = obtenerFactura();
                return fila == 2 && columna == 1
                        && factura != null && !factura.isPagada();
            }
        };
        tablaResumen = new JTable(modeloResumen);
        tablaResumen.setRowHeight(25);
        tablaResumen.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panelResumen = new JPanel(new BorderLayout());
        panelResumen.add(new JLabel("Resumen de la factura"), BorderLayout.NORTH);
        panelResumen.add(new JScrollPane(tablaResumen), BorderLayout.CENTER);
        panelTablas.add(panelResumen);

        add(panelTablas, BorderLayout.CENTER);

        // Abajo ponemos los botones y la barra del hilo
        btnCalcular = new JButton("Calcular factura");
        btnGuardar = new JButton("Guardar factura");
        btnExportar = new JButton("Exportar TXT");
        btnPagada = new JButton("Marcar como pagada");

        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.add(btnCalcular);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnPagada);
        panelBotones.add(btnExportar);

        barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setStringPainted(true);
        barraProgreso.setVisible(false);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(barraProgreso, BorderLayout.NORTH);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);
        add(panelInferior, BorderLayout.SOUTH);

        // Eventos de los botones
        ActionListener acciones = evento -> {
            Object origen = evento.getSource();

            if (origen == cbReserva) {
                if (!cargandoReservas) {
                    mostrarFactura();
                }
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

    // Mostrar reservas en curso y finalizadas
    private void cargarReservas() {
        Reserva anterior = (Reserva) cbReserva.getSelectedItem();
        int idAnterior = anterior == null ? -1 : anterior.getIdReserva();

        cargandoReservas = true;
        cbReserva.removeAllItems();
        int seleccion = -1;

        for (Reserva r : reservas) {
            // Si esta finalizada pero falta su factura, la creamos
            if (r.getEstadoReserva() == EstadoReserva.FINALIZADA
                    && r.getFactura() == null) {
                try {
                    Factura factura = r.generarFactura();
                    FacturaDAO.insertarFactura(factura);
                } catch (SQLException e) {
                    r.setFactura(null);
                    Estilo.error(this, "No se ha podido guardar la factura: " + e.getMessage());
                }
            }

            // Una reserva en curso se muestra como vista previa
            if (r.getEstadoReserva() == EstadoReserva.EN_CURSO
                    || (r.getEstadoReserva() == EstadoReserva.FINALIZADA
                        && r.getFactura() != null)) {
                cbReserva.addItem(r);
                if (r.getIdReserva() == idAnterior) {
                    seleccion = cbReserva.getItemCount() - 1;
                }
            }
        }

        if (seleccion >= 0) {
            cbReserva.setSelectedIndex(seleccion);
        }

        cargandoReservas = false;
        mostrarFactura();
    }

    // Mostrar datos reales de la reserva y de sus servicios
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
        Factura factura = reserva == null ? null : reserva.getFactura();
        boolean definitiva = reserva != null
                && reserva.getEstadoReserva() == EstadoReserva.FINALIZADA
                && factura != null;

        // Una factura pagada solo se puede consultar y exportar
        boolean sePuedeModificar = definitiva && !factura.isPagada();
        btnCalcular.setEnabled(sePuedeModificar);
        btnGuardar.setEnabled(sePuedeModificar);
        btnExportar.setEnabled(definitiva);
        btnPagada.setEnabled(sePuedeModificar);
        tablaResumen.setEnabled(sePuedeModificar);

        if (reserva == null) {
            lblEstado.setText("No hay reservas en curso o finalizadas");
            return;
        }

        lblEstado.setText(definitiva ? "Factura definitiva" : "Vista previa - sin check-out");

        long noches = reserva.calcularNoches();
        double precioNoche = reserva.getHabitacion().getPrecioNoche();
        double importeHabitacion = noches * precioNoche;
        double importeExtras = 0;

        // Recuperamos los servicios que tiene guardados esta reserva
        for (ConsumoHabitacion c : reserva.getConsumos()) {
            modeloExtras.addRow(new Object[] {
                    c.getServicio().getNombre(),
                    c.getCantidad(),
                    Estilo.euros(c.getServicio().getPrecio()),
                    Estilo.euros(c.calcularSubtotal())
            });
            importeExtras += c.calcularSubtotal();
        }

        double descuento = 0;
        double total = importeHabitacion + importeExtras;

        // Cuando hay factura definitiva usamos los importes guardados
        if (definitiva) {
            importeHabitacion = factura.getImporteHabitacion();
            importeExtras = factura.getImporteExtras();
            descuento = factura.getDescuento();
            total = factura.getTotal();
            if (noches > 0) {
                precioNoche = importeHabitacion / noches;
            }
        }

        modeloReservas.addRow(new Object[] {
                reserva.getIdReserva(),
                reserva.getCliente().mostrarInformacion(),
                reserva.getHabitacion().getNumero(),
                noches,
                Estilo.euros(precioNoche)
        });

        modeloResumen.addRow(new Object[] {"Habitación", Estilo.euros(importeHabitacion)});
        modeloResumen.addRow(new Object[] {"Servicios extra", Estilo.euros(importeExtras)});
        modeloResumen.addRow(new Object[] {"Descuento (%)", descuento});
        modeloResumen.addRow(new Object[] {"TOTAL", Estilo.euros(total)});
        modeloResumen.addRow(new Object[] {
                "Pagada", definitiva ? (factura.isPagada() ? "Sí" : "No") : "Pendiente de check-out"
        });
    }

    // Calcular el total con el descuento escrito, sin guardarlo
    private void calcularFactura() {
        if (calculando) {
            return;
        }

        Factura factura = obtenerFactura();
        if (factura == null || factura.isPagada()) {
            return;
        }

        Double descuento = obtenerDescuento();
        if (descuento == null) {
            return;
        }

        double subtotal = factura.getImporteHabitacion() + factura.getImporteExtras();
        double total = subtotal - subtotal * descuento / 100;

        if (descuento > 0) {
            modeloResumen.setValueAt("Calculando...", 3, 1);
            calcularConHilo(total);
        } else {
            barraProgreso.setVisible(false);
            modeloResumen.setValueAt(Estilo.euros(total), 3, 1);
        }
    }

    // Simular el calculo del descuento con un hilo y una barra
    private void calcularConHilo(double total) {
        calculando = true;
        barraProgreso.setValue(0);
        barraProgreso.setString("Calculando descuento...");
        barraProgreso.setVisible(true);

        // Evitar que se cambien los datos mientras avanza la barra
        cbReserva.setEnabled(false);
        tablaResumen.setEnabled(false);
        btnCalcular.setEnabled(false);
        btnGuardar.setEnabled(false);
        btnPagada.setEnabled(false);
        btnExportar.setEnabled(false);

        // La clase HiloDescuento esta en el paquete hilos
        HiloDescuento hilo = new HiloDescuento(
                barraProgreso,
                // Al terminar el hilo
                () -> {
                    modeloResumen.setValueAt(Estilo.euros(total), 3, 1);
                    barraProgreso.setValue(100);
                    barraProgreso.setString("Descuento aplicado");
                    terminarCalculo();
                },
                // Si se interrumpe el hilo
                () -> {
                    modeloResumen.setValueAt("No calculado", 3, 1);
                    barraProgreso.setString("Cálculo interrumpido");
                    terminarCalculo();
                }
        );

        hilo.start();
    }

    // Activar los controles cuando acaba el hilo
    private void terminarCalculo() {
        calculando = false;
        cbReserva.setEnabled(true);

        Factura factura = obtenerFactura();
        boolean disponible = factura != null;
        boolean sePuedeModificar = disponible && !factura.isPagada();

        tablaResumen.setEnabled(sePuedeModificar);
        btnCalcular.setEnabled(sePuedeModificar);
        btnGuardar.setEnabled(sePuedeModificar);
        btnExportar.setEnabled(disponible);
        btnPagada.setEnabled(sePuedeModificar);

        if (refrescoPendiente) {
            refrescoPendiente = false;
            refrescar();
        }
    }

    // Aplicar el descuento y guardarlo en la base de datos
    private void guardarFactura() {
        Factura factura = obtenerFactura();
        if (factura == null) {
            return;
        }
        if (factura.isPagada()) {
            Estilo.aviso(this, "La factura ya esta pagada y no se puede modificar.");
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
            Estilo.error(this, "No se ha podido guardar la factura: " + e.getMessage());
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

        // Si el usuario pulsa No, no cambiamos nada
        if (opcion != JOptionPane.YES_OPTION) {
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

    // Exportamos todas las facturas a la misma carpeta
    private void exportarFactura() {
        Factura factura = obtenerFactura();
        if (factura == null) {
            return;
        }

        // Si el descuento de la tabla es distinto al guardado, avisamos
        Double descuento = obtenerDescuento();
        if (descuento == null) {
            return;
        }
        if (descuento != factura.getDescuento()) {
            Estilo.aviso(this, "Guarda primero el descuento antes de exportar la factura.");
            return;
        }

        // Creamos la carpeta facturas si todavia no existe
        File carpeta = new File("facturas");
        if (!carpeta.exists()) {
            carpeta.mkdir();
        }

        // Cada factura tiene su propio archivo de texto
        File archivo = new File(carpeta, "Factura_" + factura.getIdFactura() + ".txt");

        try (FileWriter escritor = new FileWriter(archivo)) {
            Reserva r = factura.getReserva();

            escritor.write(factura.generarTextoFactura());
            escritor.write("\nCliente: " + r.getCliente().mostrarInformacion());
            escritor.write("\nHabitación: " + r.getHabitacion().getNumero());
            escritor.write("\nEntrada: " + r.getFechaEntrada());
            escritor.write("\nSalida: " + r.getFechaSalida());
            escritor.write("\nNoches: " + r.calcularNoches());

            for (ConsumoHabitacion c : r.getConsumos()) {
                escritor.write("\n" + c.toString());
            }

            Estilo.info(this, "Factura guardada en la carpeta facturas.");

        } catch (IOException e) {
            Estilo.error(this, "No se ha podido exportar la factura.");
        }
    }

    // Devolver la factura de la reserva seleccionada, o null
    private Factura obtenerFactura() {
        Reserva reserva = (Reserva) cbReserva.getSelectedItem();
        if (reserva == null) {
            return null;
        }
        return reserva.getFactura();
    }

    // Leer el descuento de la tabla y comprobar que sea valido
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
            double descuento = Double.parseDouble(texto.replace(",", "."));
            if (!Double.isFinite(descuento) || descuento < 0 || descuento > 100) {
                throw new NumberFormatException();
            }
            return descuento;
        } catch (NumberFormatException e) {
            Estilo.aviso(this, "El descuento debe estar entre 0 y 100.");
            return null;
        }
    }
}
