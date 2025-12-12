package ar.edu.unq.epersgeist.modelo.excepciones;

public class EspirituDominadoException extends RuntimeException {
    public EspirituDominadoException() {
        super("El Espiritu ya esta dominado por otro Espiritu");
    }
}
