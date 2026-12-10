package main;

import domain.Configuracion;
import gui.Estilo;
import hilos.HiloCargaDatos;
import hilos.HiloInicioAplicacion;

public class MainProject {

    public static void main(String[] args) {

        Configuracion.iniciarLog();

        Estilo.aplicarTema();

        HiloCargaDatos hiloCarga = new HiloCargaDatos();

        HiloInicioAplicacion hiloInicio =
                new HiloInicioAplicacion(hiloCarga);

        hiloCarga.start();

        hiloInicio.start();
    }
}