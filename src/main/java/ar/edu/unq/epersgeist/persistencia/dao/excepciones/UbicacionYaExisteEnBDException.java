package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class UbicacionYaExisteEnBDException extends RuntimeException {
    public UbicacionYaExisteEnBDException() {
        super("La ubicacion ya fue persistida en la DB");
    }
}
