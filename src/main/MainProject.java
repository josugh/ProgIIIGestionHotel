package main;

import hilos.HiloCargaDatos;
import hilos.HiloInicioAplicacion;

public class MainProject {

    public static void main(String[] args) {

        HiloCargaDatos hiloCarga = new HiloCargaDatos();

        HiloInicioAplicacion hiloInicio =
                new HiloInicioAplicacion(hiloCarga);

        hiloCarga.start();

        hiloInicio.start();
    }
}