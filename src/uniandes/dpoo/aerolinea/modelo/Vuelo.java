package uniandes.dpoo.aerolinea.modelo;

import java.util.HashMap;
import uniandes.dpoo.aerolinea.tiquetes.*;
import uniandes.dpoo.aerolinea.modelo.tarifas.*;
import uniandes.dpoo.aerolinea.modelo.cliente.*;
import uniandes.dpoo.aerolinea.exceptions.*;

public class Vuelo {
	
	private Avion avion;
	private String fecha;
	private Ruta ruta;
	private HashMap<String, Tiquete> tiquetes;
	
	public Vuelo(Ruta ruta, String fecha, Avion avions) {
		super();
		this.avion = avions;
		this.fecha = fecha;
		this.ruta = ruta;
		this.tiquetes = new HashMap<String, Tiquete>();
	}

	public Avion getAvion() {
		return avion;
	}

	public String getFecha() {
		return fecha;
	}

	public Ruta getRuta() {
		return ruta;
	}

	public HashMap<String, Tiquete> getTiquetes() {
		return tiquetes;
	}
	
	public int venderTiquetes(Cliente cliente, CalculadoraTarifas calculadora, int cantidad) throws VueloSobrevendidoException {
		int capacidad = this.avion.getCapacidad(); 
		
		if (capacidad < this.tiquetes.size() + cantidad) {
			throw new VueloSobrevendidoException(this);
		} else {
			int tarifa = calculadora.calcularTarifa(this, cliente);
			for (int i = 0; i < cantidad; i++) {
			    Tiquete tiquete = GeneradorTiquetes.generarTiquete(this, cliente, tarifa);
			    GeneradorTiquetes.registrarTiquete(tiquete);
			    cliente.agregarTiquete(tiquete);
			    this.tiquetes.put(tiquete.getCodigo(), tiquete);
			}
			return tarifa * cantidad;
		}
	}

}
