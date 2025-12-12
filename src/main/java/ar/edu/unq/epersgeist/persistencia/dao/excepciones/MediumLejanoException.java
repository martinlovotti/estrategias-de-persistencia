package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class MediumLejanoException extends RuntimeException {
    public MediumLejanoException(Long id, double distance) {
        super("El Medium con id " + id + " se encuentra a mas de " + distance + " metros de distancia");
    }
}
