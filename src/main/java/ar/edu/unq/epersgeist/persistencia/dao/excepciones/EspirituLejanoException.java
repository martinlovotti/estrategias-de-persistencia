package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class EspirituLejanoException extends RuntimeException {
    public EspirituLejanoException(Long id, double distance) {
        super("El Espiritu con id " + id +  " se encuentra a mas de " + distance + " metros de distancia");
    }
}
