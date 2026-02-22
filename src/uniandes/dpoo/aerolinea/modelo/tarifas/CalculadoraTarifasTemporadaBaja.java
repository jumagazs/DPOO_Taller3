package uniandes.dpoo.aerolinea.modelo.tarifas;

import uniandes.dpoo.aerolinea.modelo.Ruta;
import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.modelo.cliente.*;

public class CalculadoraTarifasTemporadaBaja extends CalculadoraTarifas {
		
	protected int COSTO_POR_KM_CORPORATIVO = 900;
	protected int COSTO_POR_KM_NATURAL = 600;
	protected double DESCUENTO_PEQ = 0.02;
	protected double DESCUENTO_MEDIANAS = 0.01;
	protected double DESCUENTO_GRANDES = 0.2;
	
	
	
	public CalculadoraTarifasTemporadaBaja() {
	}

	@Override
	protected int calcularCostoBase(Vuelo vuelo, Cliente cliente) {
		Ruta ruta = vuelo.getRuta();
		int distancia = calcularDistanciaVuelo(ruta);
		String tipoCliente = cliente.getTipoCliente();
		int costoBase;
		
		if(tipoCliente.equals("Corporativo")) {
			costoBase = COSTO_POR_KM_CORPORATIVO*distancia;
		} else {
			costoBase = COSTO_POR_KM_NATURAL*distancia;
		}
		return costoBase;
	}

	@Override
	protected double calcularPorcentajeDescuento(Cliente cliente) {
		double descuento = 0;
		String tipoCliente = cliente.getTipoCliente();
		if(tipoCliente.equals("Corporativo")) { 
			ClienteCorporativo corp = (ClienteCorporativo) cliente;
			int tamano = corp.getTamanoEmpresa();
			if(tamano == 1) {
				descuento = DESCUENTO_GRANDES; 
			} else if (tamano == 2) {
				descuento = DESCUENTO_MEDIANAS; 
			} else {
				descuento = DESCUENTO_PEQ; 
			}
		}
		
		return descuento;
	}

}
