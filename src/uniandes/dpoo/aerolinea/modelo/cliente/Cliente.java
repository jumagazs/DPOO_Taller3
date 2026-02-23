package uniandes.dpoo.aerolinea.modelo.cliente;

import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.tiquetes.*;
import java.util.LinkedList;
import java.util.List;

public abstract class Cliente {
	private List<Tiquete> tiquetesSinUsar;
	private List<Tiquete> tiquetesUsados;
	public Cliente() {

		this.tiquetesSinUsar = new LinkedList<Tiquete>( );
		this.tiquetesUsados =  new LinkedList<Tiquete>( );
	}
	
	public void agregarTiquete(Tiquete tiquete) {
		this.tiquetesSinUsar.add(tiquete);
	}
	
	public int calcularValorTotalTiquetes() {
		int total = 0;
		for (Tiquete tiquete:this.tiquetesSinUsar) {
			total += tiquete.getTarifa();
		}
		for (Tiquete tiquete:this.tiquetesUsados) {
			total += tiquete.getTarifa();
		}
		return total;
	}
	
	public abstract String getIdentificador();
	public abstract String getTipoCliente();
	
	public void usarTiquetes(Vuelo vuelo) { 
		
	    for(Tiquete tiquete : vuelo.getTiquetes().values()) {
	        if (tiquete.getCliente() == this) {  // solo los tiquetes de este cliente
	            this.tiquetesSinUsar.remove(tiquete);
	            this.tiquetesUsados.add(tiquete);
	            tiquete.marcarComoUsado();
	        }
	    }
		
		
	}

	public List<Tiquete> getTiquetesSinUsar() {
		return tiquetesSinUsar;
	}

	public List<Tiquete> getTiquetesUsados() {
		return tiquetesUsados;
	}
	
	
	
}
