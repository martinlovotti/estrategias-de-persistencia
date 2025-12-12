package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class UbicacionLejanaException extends RuntimeException {
    public UbicacionLejanaException(Long origen, Long destino) {
        super("La ubicacion con ID " + origen + "no esta conectada directamente a la ubicacion " + destino);
    }
}
