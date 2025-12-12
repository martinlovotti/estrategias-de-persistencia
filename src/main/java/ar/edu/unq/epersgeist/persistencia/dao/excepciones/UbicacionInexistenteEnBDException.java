package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class UbicacionInexistenteEnBDException extends RuntimeException {
    public UbicacionInexistenteEnBDException() {super("Ubicacion Inexistente en la BD");}
}
