package hilos;

import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

public class HiloDescuento extends Thread {

    private JProgressBar barraProgreso;
    private Runnable alTerminar;
    private Runnable alInterrumpir;

    public HiloDescuento(JProgressBar barraProgreso,
            Runnable alTerminar, Runnable alInterrumpir) {

        this.barraProgreso = barraProgreso;
        this.alTerminar = alTerminar;
        this.alInterrumpir = alInterrumpir;
    }

    @Override
    public void run() {

        try {
            for (int i = 20; i <= 100; i += 20) {

                Thread.sleep(400);

                int progreso = i;

                SwingUtilities.invokeLater(() -> {
                    barraProgreso.setValue(progreso);
                });
            }

            SwingUtilities.invokeLater(alTerminar);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            SwingUtilities.invokeLater(alInterrumpir);
        }
    }
}