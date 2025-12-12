package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class MediumInexistenteEnBDException extends RuntimeException {
    public MediumInexistenteEnBDException() {
        super("El medium no existe en la BD");
    }
}

