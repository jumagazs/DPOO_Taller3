package uniandes.dpoo.aerolinea.persistencia;

import java.io.File;
import java.nio.file.Files;

import org.json.JSONObject;

import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import java.io.IOException;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.HashSet;
import java.util.Set;

import uniandes.dpoo.aerolinea.modelo.*;
import uniandes.dpoo.aerolinea.exceptions.ClienteRepetidoException;
import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteTiqueteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.modelo.Ruta;
import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.cliente.ClienteCorporativo;
import uniandes.dpoo.aerolinea.modelo.cliente.ClienteNatural;
import uniandes.dpoo.aerolinea.tiquetes.GeneradorTiquetes;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;
import uniandes.dpoo.aerolinea.exceptions.AeropuertoDuplicadoException;

public class PersistenciaAerolineaJson implements IPersistenciaAerolinea {

	public PersistenciaAerolineaJson() {
		// TODO Auto-generated constructor stub
	}
	@Override
	public void cargarAerolinea(String archivo, Aerolinea aerolinea) 
	        throws IOException, InformacionInconsistenteException {
	    String jsonCompleto = new String(Files.readAllBytes(new File(archivo).toPath()));
	    JSONObject raiz = new JSONObject(jsonCompleto);

	    cargarAeropuertos(raiz.getJSONArray("aeropuertos"));
	    cargarAviones(aerolinea, raiz.getJSONArray("aviones"));
	    cargarRutas(aerolinea, raiz.getJSONArray("rutas"));
	    cargarVuelos(aerolinea, raiz.getJSONArray("vuelos"));
	}

	@Override
	public void salvarAerolinea(String archivo, Aerolinea aerolinea) throws IOException {
	    JSONObject jobject = new JSONObject();

	    salvarAeropuertos(aerolinea, jobject);
	    salvarAviones(aerolinea, jobject);
	    salvarRutas(aerolinea, jobject);
	    salvarVuelos(aerolinea, jobject);

	    PrintWriter pw = new PrintWriter(archivo);
	    jobject.write(pw, 2, 0);
	    pw.close();
	}

	private void cargarAeropuertos(JSONArray jAeropuertos) 
	        throws InformacionInconsistenteException {
	    for (int i = 0; i < jAeropuertos.length(); i++) {
	        JSONObject j = jAeropuertos.getJSONObject(i);
	        String nombre = j.getString("nombre");
	        String codigo = j.getString("codigo");
	        String ciudad = j.getString("ciudad");
	        double latitud = j.getDouble("latitud");
	        double longitud = j.getDouble("longitud");
	        try {
	            new Aeropuerto(nombre, codigo, ciudad, latitud, longitud);
	        } catch (AeropuertoDuplicadoException e) {
	            throw new InformacionInconsistenteException(e.getMessage());
	        }
	    }
	}

	private void cargarAviones(Aerolinea aerolinea, JSONArray jAviones) {
	    for (int i = 0; i < jAviones.length(); i++) {
	        JSONObject j = jAviones.getJSONObject(i);
	        aerolinea.agregarAvion(new Avion(j.getString("nombre"), j.getInt("capacidad")));
	    }
	}

	private void cargarRutas(Aerolinea aerolinea, JSONArray jRutas) 
	        throws InformacionInconsistenteException {
	    for (int i = 0; i < jRutas.length(); i++) {
	        JSONObject j = jRutas.getJSONObject(i);
	        String codigoRuta = j.getString("codigoRuta");
	        String codigoOrigen = j.getString("origen");
	        String codigoDestino = j.getString("destino");

	        Aeropuerto origen = Aeropuerto.getAeropuerto(codigoOrigen);
	        Aeropuerto destino = Aeropuerto.getAeropuerto(codigoDestino);

	        if (origen == null)
	            throw new InformacionInconsistenteException("Aeropuerto no encontrado: " + codigoOrigen);
	        if (destino == null)
	            throw new InformacionInconsistenteException("Aeropuerto no encontrado: " + codigoDestino);

	        aerolinea.agregarRuta(new Ruta(origen, destino, 
	            j.getString("horaSalida"), j.getString("horaLlegada"), codigoRuta));
	    }
	}

	private void cargarVuelos(Aerolinea aerolinea, JSONArray jVuelos) 
	        throws InformacionInconsistenteException {
	    for (int i = 0; i < jVuelos.length(); i++) {
	        JSONObject j = jVuelos.getJSONObject(i);
	        String codigoRuta = j.getString("codigoRuta");
	        String fecha = j.getString("fecha");
	        String nombreAvion = j.getString("avion");

	        try {
	            aerolinea.programarVuelo(fecha, codigoRuta, nombreAvion);
	        } catch (Exception e) {
	            throw new InformacionInconsistenteException(e.getMessage());
	        }
	    }
	}

	private void salvarAeropuertos(Aerolinea aerolinea, JSONObject raiz) {
	    JSONArray jAeropuertos = new JSONArray();
	    Set<String> vistos = new HashSet<>();
	    for (Ruta ruta : aerolinea.getRutas()) {
	        for (Aeropuerto a : new Aeropuerto[]{ruta.getOrigen(), ruta.getDestino()}) {
	            if (vistos.add(a.getCodigo())) {
	                JSONObject j = new JSONObject();
	                j.put("nombre", a.getNombre());
	                j.put("codigo", a.getCodigo());
	                j.put("ciudad", a.getNombreCiudad());
	                j.put("latitud", a.getLatitud());
	                j.put("longitud", a.getLongitud());
	                jAeropuertos.put(j);
	            }
	        }
	    }
	    raiz.put("aeropuertos", jAeropuertos);
	}

	private void salvarAviones(Aerolinea aerolinea, JSONObject raiz) {
	    JSONArray jAviones = new JSONArray();
	    for (Avion avion : aerolinea.getAviones()) {
	        JSONObject j = new JSONObject();
	        j.put("nombre", avion.getNombre());
	        j.put("capacidad", avion.getCapacidad());
	        jAviones.put(j);
	    }
	    raiz.put("aviones", jAviones);
	}

	private void salvarRutas(Aerolinea aerolinea, JSONObject raiz) {
	    JSONArray jRutas = new JSONArray();
	    for (Ruta ruta : aerolinea.getRutas()) {
	        JSONObject j = new JSONObject();
	        j.put("codigoRuta", ruta.getCodigoRuta());
	        j.put("origen", ruta.getOrigen().getCodigo());
	        j.put("destino", ruta.getDestino().getCodigo());
	        j.put("horaSalida", ruta.getHoraSalida());
	        j.put("horaLlegada", ruta.getHoraLlegada());
	        jRutas.put(j);
	    }
	    raiz.put("rutas", jRutas);
	}

	private void salvarVuelos(Aerolinea aerolinea, JSONObject raiz) {
	    JSONArray jVuelos = new JSONArray();
	    for (Vuelo vuelo : aerolinea.getVuelos()) {
	        JSONObject j = new JSONObject();
	        j.put("codigoRuta", vuelo.getRuta().getCodigoRuta());
	        j.put("fecha", vuelo.getFecha());
	        j.put("avion", vuelo.getAvion().getNombre());
	        jVuelos.put(j);
	    }
	    raiz.put("vuelos", jVuelos);
	}
}