package db;

import java.sql.SQLException;
import domain.Cliente;

// GENERADO CON IA
public class PruebaClienteDAO {

    public static void main(String[] args) {

        try {

            CrearTablas.crearTablas();

            // 1. Crear e insertar un cliente
            Cliente cliente = new Cliente(
                9999,
                "Laura",
                "Garcia",
                "PRUEBA999",
                "666123456",
                "laura@gmail.com",
                "Bilbao"
            );

            ClienteDAO.insertarCliente(cliente);
            System.out.println("Cliente insertado correctamente");

            // 2. Consultar los clientes
            System.out.println("\nLISTA DE CLIENTES:");

            for (Cliente c : ClienteDAO.obtenerClientes()) {
                System.out.println(c);
            }

            // 3. Modificar el cliente
            cliente.setTelefono("699888777");
            cliente.setClienteFrecuente(true);

            ClienteDAO.modificarCliente(cliente);
            System.out.println("\nCliente modificado correctamente");

            // Comprobar la modificación
            for (Cliente c : ClienteDAO.obtenerClientes()) {
                if (c.getIdCliente() == 9999) {
                    System.out.println("Telefono: " + c.getTelefono());
                    System.out.println("Cliente frecuente: " 
                            + c.isClienteFrecuente());
                }
            }

            // 4. Eliminar el cliente
            ClienteDAO.eliminarCliente(9999);
            System.out.println("\nCliente eliminado correctamente");

            // Comprobar la eliminación
            System.out.println("\nLISTA FINAL DE CLIENTES:");

            for (Cliente c : ClienteDAO.obtenerClientes()) {
                System.out.println(c);
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}