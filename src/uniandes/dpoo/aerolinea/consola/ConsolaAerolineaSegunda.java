
package uniandes.dpoo.aerolinea.consola;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.exceptions.VueloSobrevendidoException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.modelo.Aeropuerto;
import uniandes.dpoo.aerolinea.modelo.Avion;
import uniandes.dpoo.aerolinea.modelo.Ruta;
import uniandes.dpoo.aerolinea.modelo.cliente.ClienteCorporativo;
import uniandes.dpoo.aerolinea.modelo.cliente.ClienteNatural;
import uniandes.dpoo.aerolinea.persistencia.CentralPersistencia;
import uniandes.dpoo.aerolinea.persistencia.TipoInvalidoException;

public class ConsolaAerolineaSegunda extends ConsolaBasica {
    private Aerolinea unaAerolinea;

    public void correrAplicacion()
    {

        try
        {
            unaAerolinea = new Aerolinea();

            try {
				crearDatosDePrueba();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            unaAerolinea.cargarTiquetes("./datos/tiquetes.json", CentralPersistencia.JSON);

            System.out.println("\n===== PRUEBA: PROGRAMAR VUELO =====");
            try {
                unaAerolinea.programarVuelo("2024-12-01", "4558", "AviónA");
                System.out.println("Vuelo programado exitosamente: ruta 4558, fecha 2024-12-01");
            } catch (Exception e) {
                System.out.println("Error programando vuelo: " + e.getMessage());
            }

            // Intentar programar con avión ya ocupado 
            try {
                unaAerolinea.programarVuelo("2024-12-01", "7890", "AviónA");
                System.out.println("Vuelo programado (no debería llegar aquí)");
            } catch (Exception e) {
                System.out.println("Error esperado (avión ocupado): " + e.getMessage());
            }

            System.out.println("\n===== PRUEBA: VENDER TIQUETES =====");
            try {
                int total = unaAerolinea.venderTiquetes("Bob", "2024-12-01", "4558", 2);
                System.out.println("Tiquetes vendidos a Bob. Total: $" + total);
            } catch (VueloSobrevendidoException e) {
                System.out.println("Error: vuelo sobrevendido - " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error vendiendo tiquetes: " + e.getMessage());
            }

            // Intentar sobrevender pero por cantidad no funciona
            try {
                int total = unaAerolinea.venderTiquetes("Alice", "2024-12-01", "4558", 999);
                System.out.println("Venta exitosa ");
            } catch (VueloSobrevendidoException e) {
                System.out.println("Error esperado (sobrevendido): " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
         // Intentar sobrevender pero no existe
            try {
                int total = unaAerolinea.venderTiquetes("Alice", "2024-12-01", "1111", 1);
                System.out.println("Venta exitosa (no debería llegar aquí)");
            } catch (VueloSobrevendidoException e) {
                System.out.println("Error esperado (sobrevendido): " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            
            System.out.println("\n===== PRUEBA: CONSULTAR SALDO PENDIENTE =====");
            System.out.println("Saldo pendiente de Bob: $" + unaAerolinea.consultarSaldoPendienteCliente("Bob"));
            System.out.println("Saldo pendiente de Alice: $" + unaAerolinea.consultarSaldoPendienteCliente("Alice"));

            System.out.println("\n===== PRUEBA: REGISTRAR VUELO REALIZADO =====");
            unaAerolinea.registrarVueloRealizado("2024-12-01", "4558");
            System.out.println("Vuelo registrado como realizado");

            System.out.println("Saldo de Bob después del vuelo: $" + unaAerolinea.consultarSaldoPendienteCliente("Bob"));
        }
        catch (TipoInvalidoException e) { e.printStackTrace(); }
        catch (IOException e) { e.printStackTrace(); }
        catch (InformacionInconsistenteException e) { e.printStackTrace(); }
    }

    /**
     * Crea datos de prueba directamente en la aerolínea sin usar archivos
     */
    private void crearDatosDePrueba() throws Exception
    {
    	  // Aeropuertos
        Aeropuerto bog = new Aeropuerto("El Dorado", "BOG", "Bogotá", 4.7016, -74.1469);
        Aeropuerto mde = new Aeropuerto("José María Córdova", "MDE", "Medellín", 6.1645, -75.4233);
        Aeropuerto clo = new Aeropuerto("Alfonso Bonilla", "CLO", "Cali", 3.5432, -76.3816);

        // Aviones
        unaAerolinea.agregarAvion(new Avion("AviónA", 5));
        unaAerolinea.agregarAvion(new Avion("AviónB", 10));

        // Rutas
        unaAerolinea.agregarRuta(new Ruta(bog, mde, "600", "700", "4558"));
        unaAerolinea.agregarRuta(new Ruta(mde, clo, "800", "900", "7890"));
        unaAerolinea.agregarRuta(new Ruta(mde, clo, "630", "1000", "1111"));

        // Vuelo que coincide con el tiquete del JSON
        unaAerolinea.programarVuelo("2024-11-05", "4558", "AviónA");
        

        // Clientes que NO están en el JSON
        unaAerolinea.agregarCliente(new ClienteNatural("Juan"));
        unaAerolinea.agregarCliente(new ClienteCorporativo("Cisco", 3));

        System.out.println("Datos de prueba creados exitosamente");
    }



    public static void main(String[] args)
    {
    	ConsolaAerolineaSegunda ca = new ConsolaAerolineaSegunda();
        ca.correrAplicacion();
    }
}