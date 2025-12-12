package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class EspirituInexistenteEnBDException extends RuntimeException {
    public EspirituInexistenteEnBDException() {
        super("El espiritu no existe en la BD");
    }
}

