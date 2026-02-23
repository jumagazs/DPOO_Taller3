package uniandes.dpoo.aerolinea.modelo.cliente;

public class ClienteNatural extends Cliente {
	
	private String nombre;
	public static String NATURAL ="Natural";
	


	public ClienteNatural(String nombre) {
		super();
		this.nombre = nombre;
	}

	@Override
	public String getIdentificador() {
		
		return nombre;
	}

	@Override
	public String getTipoCliente() {
		return NATURAL;
	}

}
