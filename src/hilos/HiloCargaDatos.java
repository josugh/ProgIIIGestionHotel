package hilos;

import domain.Hotel;

public class HiloCargaDatos extends Thread {

    private Hotel hotel;
    private Exception error;

    @Override
    public void run() {

        try {

            System.out.println("Iniciando carga de datos...");

            hotel = new Hotel();

            System.out.println("Datos cargados correctamente");

        } catch (Exception e) {

            error = e;

            System.out.println("Error al cargar los datos: "
                    + e.getMessage());
        }
    }

    public Hotel getHotel() {
        return hotel;
    }

    public Exception getError() {
        return error;
    }
}