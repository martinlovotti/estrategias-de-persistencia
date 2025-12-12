package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class UbicacionesNoConectadasException extends RuntimeException {
    public UbicacionesNoConectadasException(Long origen, Long destino) {
        super("No hay camino entre las ubicaciones con ID " + origen + " y " + destino);
    }
}