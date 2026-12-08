package hilos;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import gui.VentanaLogin;

public class HiloInicioAplicacion extends Thread {

    private HiloCargaDatos hiloCarga;

    public HiloInicioAplicacion(HiloCargaDatos hiloCarga) {
        this.hiloCarga = hiloCarga;
    }

    @Override
    public void run() {

        try {

            System.out.println("Esperando a que se carguen los datos...");

            hiloCarga.join();

            if (hiloCarga.getError() != null) {

                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(
                        null,
                        "Error al cargar el hotel: "
                            + hiloCarga.getError().getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    )
                );

                return;
            }

            System.out.println("Abriendo la aplicación...");

            SwingUtilities.invokeLater(() ->
                new VentanaLogin(hiloCarga.getHotel())
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Inicio interrumpido");
        }
    }
}